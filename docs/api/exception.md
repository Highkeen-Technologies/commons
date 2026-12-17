# Exceptions & error handling

**Modules:** `commons-exception`, `commons-api-client-exception-handler-reactive`
**Related:** the global handlers in [`commons-util`](util.md#global-exception-handlers-servlet) and [`commons-util-reactive`](util.md#commons-util-reactive) turn these exceptions into JSON responses.

```xml
<dependency>
    <groupId>com.highkeen.commons</groupId>
    <artifactId>commons-exception</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

---

## Exception hierarchy

Package `com.highkeen.commons.util.business.exception`. All are unchecked (`RuntimeException`).

| Class | HTTP status (via `HttpStatusMap`) | Use when |
|---|---|---|
| `HighkeenException` | 400 Bad Request | Generic business/validation failure |
| `HighkeenDataNotFoundException` | 404 Not Found | Requested entity does not exist |
| `HighkeenOperationLockedException` | 423 Locked | Resource is locked / being processed |
| `HighkeenInvalidOperationException` | 400 Bad Request | Operation not allowed in current state |
| `HighkeenInternalErrorException` | 500 Internal Server Error | Unexpected internal failure |

Every class has the same four constructors:

```java
new HighkeenException(String errorCd, String message)
new HighkeenException(String errorCd, String message, Throwable cause)
new HighkeenException(String message, Throwable cause)
new HighkeenException(Throwable cause)
```

`getErrorCd()` returns the error code (with the `(errorCd, message, cause)` constructor too, so a wrapped cause doesn't lose the code).

### Example — throwing from a service

```java
import com.highkeen.commons.exception.message.ExceptionMessage;
import com.highkeen.commons.util.business.exception.HighkeenDataNotFoundException;
import com.highkeen.commons.util.business.exception.HighkeenException;

public Mono<Policy> findPolicy(String id) {
    return policyRepository.findById(id)
        .switchIfEmpty(Mono.error(new HighkeenDataNotFoundException(
                ExceptionMessage.DATA_NOT_FOUND.getErrorCd(),
                "Policy " + id + " not found")));
}

public void cancel(Policy policy) {
    if (policy.isCancelled()) {
        throw new HighkeenException(
                ExceptionMessage.INVALID_OPERATION.getErrorCd(),
                "Policy is already cancelled");
    }
}
```

With `commons-util-reactive` (or `commons-util`) on the classpath the caller receives:

```http
HTTP/1.1 404 Not Found
Content-Type: application/json

{ "code": "ERR-01", "message": "Policy P-100 not found", "timestamp": 1765843200000 }
```

---

## `ExceptionMessage` — standard error codes

Package `com.highkeen.commons.exception.message`.

| Constant | `getErrorCd()` | `getErrorDesc()` |
|---|---|---|
| `DATA_NOT_FOUND` | `ERR-01` | Data not found |
| `INVALID_DATA` | `ERR-02` | *(empty)* |
| `INVALID_OPERATION` | `ERR-03` | Operation not allowed |
| `FAILED_OPERATION` | `ERR-04` | Operation failed |
| `MISSING_PARAMETER` | `ERR-05` | Missing parameter |
| `SQL_ERROR` | `ERR-06` | SQL Exception |
| `UNAUTH` | `ERR-07` | Unauthorized |
| `SERVER_ERROR` | `ERR-08` | Internal server error |
| `UNIQUE_CONSTRAINT_ERROR` | `ERR-09` | *(empty)* |
| `VALIDATION_FAILED` | `ERR-10` | Validation Failed |

```java
throw new HighkeenException(ExceptionMessage.MISSING_PARAMETER.getErrorCd(),
                            ExceptionMessage.MISSING_PARAMETER.getErrorDesc() + ": orgCode");
```

---

## `HttpStatusMap`

Package `com.highkeen.commons.exception.constant`. Two-way mapping between exception class and HTTP status.

| Method | Description |
|---|---|
| `static HttpStatus getStatus(Class<? extends HighkeenException> clazz)` | Status for an exception class. Subclasses of your own inherit the status of the nearest mapped superclass, so `class PolicyNotFound extends HighkeenDataNotFoundException` gives 404. |
| `static HighkeenException getExceptionObject(HttpStatus status, String code, String message)` | Builds the matching exception for a status: 404 → `HighkeenDataNotFoundException`, 423 → `HighkeenOperationLockedException`, 500 → `HighkeenInternalErrorException`, anything else → `HighkeenException`. |

```java
HttpStatus status = HttpStatusMap.getStatus(HighkeenDataNotFoundException.class); // NOT_FOUND

HighkeenException ex = HttpStatusMap.getExceptionObject(HttpStatus.LOCKED, "ERR-LOCK", "Claim is locked");
// ex instanceof HighkeenOperationLockedException
```

---

## `ResponseMessage` — error response body (servlet)

Package `com.highkeen.commons.util.rest.api.model`. Immutable; built with a fluent builder. Extends `MessageWrapper` (`getMessage()`).

```java
ResponseMessage body = ResponseMessage.builder()
        .withCode("ERR-03")
        .withMessage("Operation not allowed")
        .withTimestamp(DateUtil.getUtcTime())
        .build();

return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
```

Predefined constants: `BLANK_TOKEN`, `INVALID_TOKEN`, `INVALID_CREDENTIAL`, `JWT_TOKEN_EXPIRED`, `USER_ACCESS_DENIED`, `UNAUTHORIZED`, `ACCOUNT_INACTIVE` (all with code `TL-UNAUTH`) and `DATA_NOT_FOUND`.

---

## `RestException`

Package `com.highkeen.commons.util.rest.exception`. Carries a ready-made `ResponseEntity<ResponseMessage>`; `RestExceptionHandler` in `commons-util` returns it verbatim. Use it when you need full control over status and body in a servlet app.

```java
throw new RestException(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                      .body(ResponseMessage.JWT_TOKEN_EXPIRED));
```

---

## `ParseException`

Package `com.highkeen.commons.parser.excepion` (note the package spelling). Simple `RuntimeException(String message)` for parser failures.

---

## Reactive client error mapping

**Module:** `commons-api-client-exception-handler-reactive`
**Class:** `com.highkeen.commons.api.exception.handler.reactive.ReactiveAPiExceptionHelper`

| Method | Description |
|---|---|
| `static Mono<Throwable> errorDeligator(ClientResponse response)` | If the response is 4xx/5xx, reads the body as `{ "code", "message" }` and emits the matching `HighkeenException` (via `HttpStatusMap.getExceptionObject`). An empty or non-JSON error body still gives an exception, with `null` code and message. A 5xx other than 500 (e.g. 502, 503) becomes `HighkeenInternalErrorException`. For a non-error response it completes empty. |

Use it with `WebClient.retrieve().onStatus(...)` so that errors from another Highkeen service are re-thrown as the same exception type locally — and are then rendered with the same status by your own global handler.

```java
import com.highkeen.commons.api.exception.handler.reactive.ReactiveAPiExceptionHelper;

public Mono<MemberDto> getMember(String memberId) {
    return webClient.get()
            .uri("http://member-service/api/v1/members/{id}", memberId)
            .retrieve()
            .onStatus(HttpStatusCode::isError, ReactiveAPiExceptionHelper::errorDeligator)
            .bodyToMono(MemberDto.class);
}
// member-service returns 404 {"code":"ERR-01","message":"Member not found"}
// → this Mono errors with HighkeenDataNotFoundException("ERR-01", "Member not found")
```
