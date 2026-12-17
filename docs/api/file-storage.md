# File storage & processing

**Module:** `commons-file-storage-processor` (depends on `commons-exception`; Apache POI, OpenCSV, Reactor)

```xml
<dependency>
    <groupId>com.highkeen.commons</groupId>
    <artifactId>commons-file-storage-processor</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

Package root: `com.highkeen.commons.file.storage`

| Area | Classes |
|---|---|
| Storage | `FileStorage`, `FileStorageProvider`, `FileSystemStorageImpl`, `FileStorageProviderConfig` |
| Parsing (file → `Flux<Map>`) | `FileParser`, `CsvParserImpl`, `ExcelParserImpl` |
| Writing (`Flux<Map>` → file) | `FileWriter`, `CsvWriterImpl`, `ExcelFileWriterImpl` |
| Helpers | `InputStreamUtils` |

Parsers and writers are **back-pressure aware**: rows are read/written one at a time as the subscriber requests them, so large files don't need to fit in memory (Excel parsing still loads the workbook).

---

## Storage

### Configuration — `com.highkeen.commons.file.storage.*`

| Property | Required | Description |
|---|---|---|
| `provider` | yes | `FILESYSTEM` (the only provider so far) |
| `uri` | yes | Base directory |

```yaml
com.highkeen.commons.file.storage:
  provider: FILESYSTEM
  uri: /var/data/highkeen
```

### `FileStorageProvider`

`@Component`. `FileStorage getInstance()` returns a storage for the configured provider (new instance per call).

### `FileStorage`

All paths are relative to the base `uri`. `directoryName` may be `null`/empty or contain several levels (`uploads/2026`). A directory or file name that would point outside the base directory (such as `../../etc/passwd`) is rejected with `HighkeenException` (`ERR-10`, "Invalid file path"), so user-supplied file names are safe to pass.

| Method | Description |
|---|---|
| `void write(String dir, String fileName, InputStream is)` | Copy stream to file (overwrites); creates missing directories. |
| `InputStream readAsInputStream(String dir, String fileName)` | Open a file. |
| `OutputStream createOutputStream(String dir, String fileName)` | Open a file for writing (use with the writers); creates missing directories. |
| `Mono<Void> create(String path)` | Create a directory and any missing parents, when subscribed. |
| `Flux<DataBuffer> read(String dir, String fileName)` | Stream the file without blocking, when subscribed (e.g. to return it from a WebFlux endpoint). |

A missing file gives `HighkeenDataNotFoundException` (HTTP 404); other I/O errors are wrapped in `HighkeenException`.

### Example — save an uploaded file (WebFlux)

```java
@PostMapping(value = "/uploads", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
Mono<String> upload(@RequestPart("file") FilePart file) {
    FileStorage storage = fileStorageProvider.getInstance();
    String dir = "uploads/" + LocalDate.now();
    return storage.create(dir)
        .then(Mono.fromCallable(() -> {
                InputStream in = InputStreamUtils.getInputStreamFromFluxDataBuffer(file.content());
                storage.write(dir, file.filename(), in);
                return dir + "/" + file.filename();
            }).subscribeOn(Schedulers.boundedElastic()));
}
```

`write` creates missing directories itself; `create` is for making an empty directory up front.

### Example — download a stored file (WebFlux)

```java
@GetMapping("/uploads/{day}/{name}")
Flux<DataBuffer> download(@PathVariable String day, @PathVariable String name) {
    return fileStorageProvider.getInstance().read("uploads/" + day, name);
}
```

### `InputStreamUtils`

| Method | Description |
|---|---|
| `static InputStream getInputStreamFromFluxDataBuffer(Flux<DataBuffer>)` | Pipes a reactive body into a blocking `InputStream` (writes on `boundedElastic`). Read it on a blocking-friendly scheduler. |

---

## Parsing

```java
public interface FileParser {
    Flux<Map<String, Object>> parse();
}
```

Each emitted `Map` is one data row: header name → cell value, in column order.

### `CsvParserImpl`

| Constructor | |
|---|---|
| `CsvParserImpl(InputStream in)` | Comma-separated |
| `CsvParserImpl(InputStream in, char separator)` | Custom separator |

The first line is the header. Values are `String`s.

```java
try (InputStream in = storage.readAsInputStream("uploads", "members.csv")) {
    new CsvParserImpl(in, ';').parse()
        .doOnNext(row -> log.info("{}", row))           // {NAME=Asha, DOB=21/04/1990, PLAN=PL100231}
        .blockLast();
}
```

### `ExcelParserImpl`

Reads `.xlsx` (falls back to `.xls`).

| Constructor | |
|---|---|
| `ExcelParserImpl(InputStream in)` | Header row 0, data from row 1, first sheet |
| `ExcelParserImpl(InputStream in, String sheetName)` | Named sheet |
| `ExcelParserImpl(InputStream in, int headerRowNum, int dataRowNum)` | Custom rows (0-based); `dataRowNum` must be > `headerRowNum` |
| `ExcelParserImpl(InputStream in, int headerRowNum, int dataRowNum, String sheetName)` | All options |

Cell values: text → `String`; boolean → `Boolean`; date-formatted cells → `java.util.Date`; whole numbers → `Long` (so IDs and phone numbers such as `9876543210` keep every digit); other numbers → `Double`; formulas → their cached result. Blank cells are left out of the row map, and completely empty rows are skipped. Columns are matched by position to the header row, so a blank cell never shifts later values. A missing sheet fails the `Flux` with `HighkeenException` ("Sheet 'x' not found"). The workbook is closed when the `Flux` completes, fails or is cancelled.

### Example — parse, validate and count (combining modules)

```java
Mono<ValidateProcessStepResponse> validate(String dir, String fileName, MemberUploadConfig cfg) {
    return Mono.fromCallable(() -> storage.readAsInputStream(dir, fileName))
        .flatMapMany(in -> new ExcelParserImpl(in, cfg.getHeaderRowNum(), cfg.getStartDataRowNum())
                .parse()
                .doFinally(s -> closeQuietly(in)))
        .map(row -> validateRow(row, cfg.getFields()))         // BasicFieldValidator — see base-util.md
        .reduce(new long[2], (acc, ok) -> { acc[ok ? 0 : 1]++; return acc; })
        .map(acc -> ValidateProcessStepResponse.builder()
                .successRecords(acc[0]).failedRecords(acc[1]).build())
        .subscribeOn(Schedulers.boundedElastic());
}
```

---

## Writing

```java
public interface FileWriter {
    Mono<Void> write();
}
```

Nothing is written until you subscribe to `write()`. The `OutputStream` is closed when done.

### `CsvWriterImpl`

| Constructor | |
|---|---|
| `CsvWriterImpl(List<String> headers, Flux<Map<String,Object>> data, OutputStream out)` | `,` separator, no quoting |
| `CsvWriterImpl(List<String> headers, Flux<Map<String,Object>> data, int buffer, OutputStream out, boolean noQuoteCharacter, char separator)` | Flushes every `buffer` rows |

Values are written with `toString()`; missing keys become empty cells.

```java
Flux<Map<String, Object>> rows = memberRepository.findAll()
        .map(m -> Map.of("ID", m.getId(), "NAME", m.getName(), "PLAN", m.getPlanCode()));

OutputStream out = storage.createOutputStream("reports", "members.csv");
new CsvWriterImpl(List.of("ID", "NAME", "PLAN"), rows, out).write().block();
```

### `ExcelFileWriterImpl`

Streams to `.xlsx` with `SXSSFWorkbook` (keeps `buffer` rows in memory, default 100). Header row is bold, bordered and frozen.

| Constructor | |
|---|---|
| `ExcelFileWriterImpl(OutputStream out, List<String> columns, Flux<Map<String,Object>> data)` | |
| `ExcelFileWriterImpl(OutputStream out, List<String> columns, Flux<Map<String,Object>> data, int buffer)` | |

Supported value types: `String`, `Boolean`, any `Number` (`Integer`, `Long`, `BigDecimal`, `Double`, ...), `Date`, `LocalDate` and `LocalDateTime` (shown as `yyyy-mm-dd`). Any other value is written with `toString()`; `null` leaves the cell blank. A `Collection` value produces an in-cell **drop-down** with those options (handy for upload templates). Excel stores every number as a double, so values beyond 15 significant digits lose precision; write those as `String`.

### Example — downloadable upload template with drop-downs

```java
@GetMapping("/templates/members.xlsx")
Mono<Void> template(ServerHttpResponse response) {
    Map<String, Object> exampleRow = Map.of(
            "NAME", "Asha Rao",
            "RELATIONSHIP", List.of("SELF", "SPOUSE", "CHILD", "PARENT"),   // drop-down
            "SUM_INSURED", 500000d);

    response.getHeaders().setContentType(MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));

    return Mono.fromCallable(() -> {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            new ExcelFileWriterImpl(out, List.of("NAME", "RELATIONSHIP", "SUM_INSURED"), Flux.just(exampleRow))
                    .write().block();
            return out.toByteArray();
        })
        .subscribeOn(Schedulers.boundedElastic())
        .flatMap(bytes -> response.writeWith(Mono.just(response.bufferFactory().wrap(bytes))));
}
```
