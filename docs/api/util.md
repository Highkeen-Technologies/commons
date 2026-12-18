# Servlet & reactive utilities

- [`commons-util`](#commons-util) — Spring MVC (servlet) applications
- [`commons-util-reactive`](#commons-util-reactive) — Spring WebFlux applications

Use one or the other, not both.

---

## commons-util

```xml
<dependency>
    <groupId>com.highkeen.commons</groupId>
    <artifactId>commons-util</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

Also re-exports `commons-dto`, `commons-base-util` and `commons-exception`.

### Global exception handlers (servlet)

Package `com.highkeen.commons.util.rest.exception.handler`. All are `@ControllerAdvice` beans, auto-configured in servlet web applications. Declare your own bean of a handler's type to replace it.

| Handler | Handles | Response |
|---|---|---|
| `HighkeenExceptionHandler` (highest precedence) | `HighkeenException` and subclasses | Status from `HttpStatusMap`; body `ResponseMessage{code, message, timestamp}` |
| `RestExceptionHandler` (highest precedence) | `RestException` | The exception's own `ResponseEntity` |
| `InternalErrorHandler` (lowest precedence) | Any other `Exception` | `AccessDeniedException` → 401; everything else → 500 `"Internal server error"` |

Example controller:

```java
@RestController
@RequestMapping("/api/v1/plans")
class PlanController {

    @GetMapping("/{code}")
    PlanDto get(@PathVariable String code) {
        return planService.find(code)
            .orElseThrow(() -> new HighkeenDataNotFoundException("ERR-01", "Plan " + code + " not found"));
    }
}
```

```http
GET /api/v1/plans/PL000000  →  404
{ "message": "Plan PL000000 not found", "timestamp": 1765843200000, "code": "ERR-01" }
```

### `CommonUtil`

Static helpers.

| Method | Description |
|---|---|
| `isNullOrEmpty(String)` | `null` or blank. |
| `nextId()` | Upper-case random UUID. |
| `randomAlphaNumericGenerator(int length)` | Secure random alphanumeric string. |
| `getCurrentTimeStamp()` | `yyyyMMddHHmmss` (JVM zone). |
| `exceptionToString(Throwable)` | Stack trace as string. |
| `isLongValEqual(Long, Long)` | Null-safe equality (both null → `false`). |
| `concatStrings(Optional<String>...)` | Concatenation; empty if any input is empty. |
| `isValidTimeZone(String id)` | Checks against `TIMEZONES`. |
| `TIMEZONES` | All JVM zones as `TimeZone(id, "Asia/Kolkata(+05:30)")` DTOs — handy for a time-zone dropdown. |
| `getCommaSeparatedValue(ArrayList<String>, String delimiter)` | `String.join`. |
| `getArrayOfStringFromStringValueByDelimiter(String, String regex)` | Split; `null` for empty input. |
| `setDomainStatus(DomainStatus)` / `getDomainStatus()` | Thread-local `NONE`/`ACTIVE`/`INACTIVE` flag for filtering queries. |
| `generateSymPubKey()` / `generateAsymPubKey()` | AES-128 key bytes / RSA-1024 public key bytes. |

```java
String ref = CommonUtil.randomAlphaNumericGenerator(10);          // e.g. "aZ8kP0qL1x"
List<String> tags = CommonUtil.getArrayOfStringFromStringValueByDelimiter("gold,silver", ",");
Optional<String> full = CommonUtil.concatStrings(Optional.of("Asha "), Optional.of("Rao")); // "Asha Rao"
```

### `ExcelUtil`

| Method | Description |
|---|---|
| `static List<String> getColumns(File file, String sheetName)` | Header names in row 0. |
| `static List<String> getColumns(File file, int rowNumber, String sheetName)` | Header names in `rowNumber` (zero-based). Supports `.xlsx` and `.xls`. |

`sheetName` selects the sheet by name; `null` or empty reads the first sheet. Cells are returned as displayed in Excel (a numeric header `2026` stays `"2026"`). A missing sheet or empty header row throws `IllegalArgumentException` naming the sheet or row.

```java
List<String> headers = ExcelUtil.getColumns(new File("/data/members.xlsx"), 0, "Members");
List<String> first   = ExcelUtil.getColumns(new File("/data/members.xlsx"), null);   // first sheet
```

### `FileUploadUtil`

Auto-configured when the property `value.from.file` (target directory) is set.

| Method | Description |
|---|---|
| `String convertBase64ToFile(String base64, String mimeType)` | Writes the decoded bytes as `<uuid>.<subtype>` (e.g. `image/png` → `.png`) under the directory; returns the path, `null` on error. |
| `String convertFileToBase64(String path)` | Reads a file into base64; `null` on error. |

```java
String path = fileUploadUtil.convertBase64ToFile(request.getContent(), "application/pdf");
```

### `IntSerial`

Thread-safe counter: `new IntSerial()` / `new IntSerial(start)`, then `getNext()`.

### `IEncryptorDecryptor`

Interface only (no implementation shipped): `encrypt`, `decrypt`, `encryptToBase64`, `decryptToBase64`, `encryptText`, `decryptText`.

### JDBC type setters

Package `com.highkeen.commons.jdbc`. Strategy objects for binding values to a `PreparedStatement` by type.

```java
public interface IJdbcDatatypeSetter<T> {
    default T convert(Object data) throws SQLException;
    default void convertAndSet(PreparedStatement ps, Object data, int parameterIndex) throws SQLException;
    void setData(PreparedStatement ps, T data, int parameterIndex) throws SQLException;
}
```

Implementations: `JdbcStringTypeSetter`, `JdbcIntegerTypeSetter`, `JdbcLongTypeSetter`, `JdbcShortTypeSetter`, `JdbcByteTypeSetter`, `JdbcFloatTypeSetter`, `JdbcDoubleTypeSetter`, `JdbcBigDecimalTypeSetter`, `JdbcBooleanTypeSetter`, `JdbcDateTypeSetter`, `JdbcTimeTypeSetter`, `JdbcTimestampTypeSetter`, `JdbcBlobTypeSetter`, `JdbcClobTypeSetter`, `JdbcArrayTypeSetter`, `JdbcRefTypeSetter`.

```java
Map<Integer, IJdbcDatatypeSetter<?>> setters = Map.of(
        Types.VARCHAR, new JdbcStringTypeSetter(),
        Types.BIGINT,  new JdbcLongTypeSetter());

try (PreparedStatement ps = conn.prepareStatement("insert into member(name, sum_insured) values (?, ?)")) {
    setters.get(Types.VARCHAR).convertAndSet(ps, "Asha", 1);
    setters.get(Types.BIGINT).convertAndSet(ps, 500000L, 2);
    ps.executeUpdate();
}
```

### Classes from `commons-base-util`

`commons-util` depends on `commons-base-util`, so `AuditUtil`, `FileUtil`, `JsonUtil`, `Pair`, `YamlPropertySourceFactory` and `VerificationURLConfiguration` are available here too — see [base utilities](base-util.md).

---

## commons-util-reactive

```xml
<dependency>
    <groupId>com.highkeen.commons</groupId>
    <artifactId>commons-util-reactive</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

### `HighkeenReactiveExceptionHandler`

Package `com.highkeen.commons.util.reactive.rest.exception.handler`. A WebFlux `AbstractErrorWebExceptionHandler` registered with highest precedence. It turns every error into:

```json
{ "code": "<error code>", "message": "<message>", "timestamp": 1765843200000 }
```

| Error | Status | `code` / `message` |
|---|---|---|
| `HighkeenException` (or subclass) | `HttpStatusMap.getStatus(...)` (400 / 404 / 423) | exception's `errorCd` / message |
| Any exception whose cause chain contains a `HighkeenException` (e.g. thrown inside an Axon command handler and wrapped by `CompletableFuture`) | as above | as above |
| `AccessDeniedException` | 401 | `ERR-07` / Unauthorized |
| anything else | 500 | `ERR-08` / Internal server error |

Auto-configured in reactive web applications; it replaces Spring Boot's default WebFlux error handler. No code is needed in handlers — just emit errors:

```java
@GetMapping("/claims/{id}")
Mono<ClaimDto> get(@PathVariable String id) {
    return claimService.find(id)
        .switchIfEmpty(Mono.error(new HighkeenDataNotFoundException("ERR-01", "Claim not found")));
}
```

Axon command handlers: throw `HighkeenException`s directly. Axon 5 hands the original exception to the caller, and the handler finds it in the cause chain — see [axon.md](axon.md#errors-from-command-handlers).

### `GlobalErrorAttributes`

`DefaultErrorAttributes` subclass with a package-private `getErrorAttr(...)` helper producing the same `(status, body)` pair. Not registered as a bean; kept for custom error-attribute setups.

### `JsonUtil`

Provided by `commons-base-util` (a dependency of this module) — see [`JsonUtil`](base-util.md#jsonutil).
