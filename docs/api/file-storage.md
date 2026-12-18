# File storage & processing

**Module:** `commons-file-storage-processor` (depends on `commons-exception`; Apache POI, OpenCSV, Reactor; optionally the AWS SDK v2 for S3)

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
| Storage | `FileStorage`, `FileStorageProvider`, `FileSystemStorageImpl`, `S3StorageImpl`, `FileStorageProviderConfig` |
| Parsing (file → `Flux<Map>`) | `FileParser`, `CsvParserImpl`, `ExcelParserImpl` |
| Writing (`Flux<Map>` → file) | `FileWriter`, `CsvWriterImpl`, `ExcelFileWriterImpl` |
| Helpers | `InputStreamUtils` |

Parsers and writers are **back-pressure aware**: rows are read/written one at a time as the subscriber requests them, so large files don't need to fit in memory (Excel parsing still loads the workbook).

---

## Storage

### Configuration — `com.highkeen.commons.file.storage.*`

| Property | Required | Description |
|---|---|---|
| `provider` | yes | `FILESYSTEM` or `S3` |
| `uri` | `FILESYSTEM` | Base directory |
| `s3.bucket` | `S3` | Bucket name |
| `s3.prefix` | no | Key prefix, e.g. the service name. Files are stored under `prefix/directory/fileName`. |
| `s3.region` | no | AWS region, e.g. `ap-south-1`. Default: the AWS region lookup (`AWS_REGION`, profile, instance metadata). |
| `s3.endpoint` | no | Endpoint of an S3-compatible store such as MinIO or LocalStack. Leave empty for AWS. |
| `s3.path-style-access` | no | `true` for `endpoint/bucket/key` URLs; usually needed with `s3.endpoint`. Default `false`. |

```yaml
# Local disk
com.highkeen.commons.file.storage:
  provider: FILESYSTEM
  uri: /var/data/highkeen
```

```yaml
# AWS S3
com.highkeen.commons.file.storage:
  provider: S3
  s3:
    bucket: highkeen-documents
    prefix: member-service
    region: ap-south-1
```

### S3

S3 needs the AWS SDK, which the library declares as optional, so add it to the service:

```xml
<dependency>
    <groupId>software.amazon.awssdk</groupId>
    <artifactId>s3</artifactId>
    <version>2.61.2</version>   <!-- or import software.amazon.awssdk:bom -->
</dependency>
```

**Credentials** come from the AWS default credentials chain, never from these properties: an IAM role (EKS/ECS/EC2) in production, `AWS_ACCESS_KEY_ID` / `AWS_SECRET_ACCESS_KEY` environment variables, or `~/.aws` profiles locally. The role needs `s3:PutObject`, `s3:GetObject` and `s3:AbortMultipartUpload` on `arn:aws:s3:::<bucket>/<prefix>/*`.

How the `FileStorage` methods behave on S3:

- **`write` / `createOutputStream`** stream the content in 8 MiB parts (multipart upload), so files of any size work without knowing the length up front and memory use stays at one part. Files up to 8 MiB are sent in one request. If the input fails during `write`, the upload is aborted and nothing is stored. The content type is guessed from the file name (`members.csv` → `text/csv`).
- **`read` / `readAsInputStream`** stream the object. A missing key gives `HighkeenDataNotFoundException` (HTTP 404). `read` runs the blocking SDK call on `boundedElastic`, so it is safe to return from a WebFlux endpoint.
- **`create`** does nothing except check the name: S3 has no directories, and `write` doesn't need one.
- Names are checked as on the file system: `..` is rejected, so one service can't reach another service's prefix.

Add a lifecycle rule "delete incomplete multipart uploads after 1 day" to the bucket. It cleans up uploads abandoned by a crash, which `write` can't abort.

To configure the client yourself (custom credentials provider, retries, a client shared with other code), skip the provider and create the storage directly. The storage won't close a client you pass in:

```java
@Bean
FileStorage documentStorage(S3Client s3Client) {
    return new S3StorageImpl(s3Client, "highkeen-documents", "member-service");
}
```

**Local development with MinIO:**

```yaml
com.highkeen.commons.file.storage:
  provider: S3
  s3:
    bucket: highkeen-documents
    region: us-east-1
    endpoint: http://localhost:9000
    path-style-access: true
# credentials: export AWS_ACCESS_KEY_ID=minioadmin AWS_SECRET_ACCESS_KEY=minioadmin
```

### `FileStorageProvider`

Auto-configured bean (with `FileStorageProviderConfig`). `FileStorage getInstance()` returns the storage for the configured provider. It is created on first use and shared; an S3 client created this way is closed when the application shuts down. A missing setting (no `provider`, no `uri` for `FILESYSTEM`, no `s3.bucket` for `S3`, or no AWS SDK on the classpath for `S3`) fails with an `IllegalStateException` naming the property.

### `FileStorage`

All paths are relative to the base `uri` (`FILESYSTEM`) or `s3.prefix` (`S3`). `directoryName` may be `null`/empty or contain several levels (`uploads/2026`). A directory or file name that would point outside the base directory (such as `../../etc/passwd`) is rejected with `HighkeenException` (`ERR-10`, "Invalid file path"), so user-supplied file names are safe to pass.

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

`write` creates missing directories itself; `create` is for making an empty directory up front (on S3 it only checks the name).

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

The file is read as UTF-8 and the first line is the header. Values are `String`s, keyed by header in column order. Rows are read on demand, and the stream is closed when the `Flux` completes, fails or is cancelled. Blank lines are skipped and an empty file gives no rows. A row with a different number of values than the header, or a read error, fails the `Flux` with an `IOException`.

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

The file is written as UTF-8. Values are written with `toString()`; missing keys become empty cells. If `data` fails, the file is closed and `write()` fails with the same error; cancelling `write()` cancels `data`.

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
