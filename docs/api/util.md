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
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

Also re-exports `commons-dto`, `commons-base-util` and `commons-exception`.

### Global exception handlers (servlet)

Package `com.highkeen.commons.util.rest.exception.handler`. All are `@ControllerAdvice` beans, active once `com.highkeen.commons.util.rest` is component-scanned.

| Handler | Handles | Response |
|---|---|---|
| `HighkeenExceptionHandler` (highest precedence) | `HighkeenException` and subclasses | Status from `HttpStatusMap`; body `ResponseMessage{code, message, timestamp}` |
| `RestExceptionHandler` (highest precedence) | `RestException` | The exception's own `ResponseEntity` |
| `InternalErrorHandler` (lowest precedence) | Any other `Exception` | `AccessDeniedException` → 401; everything else → 500 `"Intrnal server error"` |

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
| `static List<String> getColumns(File file, int rowNumber, String sheetName)` | Header names in `rowNumber`. Supports `.xlsx` and `.xls`. |

```java
// Any non-empty sheet name currently reads the first sheet (see note below)
List<String> headers = ExcelUtil.getColumns(new File("/data/members.xlsx"), 0, "Members");
```

> ⚠️ Sheet selection is inverted: a non-empty `sheetName` reads the **first** sheet; passing `null`/empty fails. See [KNOWN-ISSUES](../KNOWN-ISSUES.md).

### `FileUploadUtil`

`@Component`; requires property `value.from.file` (target directory).

| Method | Description |
|---|---|
| `String convertBase64ToFile(String base64, String mimeType)` | Writes the decoded bytes as `<uuid>.<subtype>` (e.g. `image/png` → `.png`) under the directory; returns the path, `null` on error. |
| `String convertFileToBase64(String path)` | Reads a file into base64; `null` on error. |

```java
String path = fileUploadUtil.convertBase64ToFile(request.getContent(), "application/pdf");
```

### `IntSerial`

Thread-safe counter: `new IntSerial()` / `new IntSerial(start)`, then `getNext()`.

### `IEncryportDecryptor`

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

### Other classes

| Class | Note |
|---|---|
| `FtpWatcherEvent`, `FtpWatcherEventPublisher` | Spring `ApplicationEvent` (`ADDED`, `EDITED`, `REMOVED`) for FTP directory changes. The watcher implementations (`FtpWatcher`, `ftp.*`) are currently commented out. |
| `AuditUtil`, `FileUtil`, `JsonUtil`, `Pair`, `YamlPropertySourceFactory`, `VerificationURLConfiguration` | Duplicates of the classes in [`commons-base-util`](base-util.md) (same package names). Prefer the `commons-base-util` versions. |

---

## commons-util-reactive

```xml
<dependency>
    <groupId>com.highkeen.commons</groupId>
    <artifactId>commons-util-reactive</artifactId>
    <version>0.0.1-SNAPSHOT</version>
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
| Axon `CommandExecutionException` whose details hold a `HighkeenException` | as above | as above |
| Axon `CommandExecutionException` without details | 500 | `ERR-08` / Internal server error |
| `AccessDeniedException` | 401 | `ERR-07` / Unauthorized |
| anything else | 500 | `ERR-08` / Internal server error |

Enable by component-scanning `com.highkeen.commons.util.reactive`. No code is needed in handlers — just emit errors:

```java
@GetMapping("/claims/{id}")
Mono<ClaimDto> get(@PathVariable String id) {
    return claimService.find(id)
        .switchIfEmpty(Mono.error(new HighkeenDataNotFoundException("ERR-01", "Claim not found")));
}
```

Axon command handlers: `CommonMessageHandlerWrapperInterceptor` (in [`commons-core-api`](core-api.md)) wraps handler exceptions into `CommandExecutionException` with the original exception as *details*, so a `HighkeenException` thrown inside an aggregate reaches the client with the right status.

### `GlobalErrorAttributes`

`DefaultErrorAttributes` subclass with a package-private `getErrorAttr(...)` helper producing the same `(status, body)` pair. Not registered as a bean; kept for custom error-attribute setups.

### `JsonUtil`

Same API as [`commons-base-util` `JsonUtil`](base-util.md#jsonutil).
