# Reactive HTTP client (configuration-driven API calls)

**Modules:**

| Module | Contents |
|---|---|
| `commons-api-http-client-reactive-vo` | Value objects that describe an API call: `ApiConfigurationVO`, `PathVariableVO`, `QueryParameterVO`, `ResponseVO`, `ApiRequestVO`, `ApiRequestWithIdentity` |
| `commons-api-http-client-reactive` | `HttpClientReactiveUtil` (execute one call) and `APIResponseAggregator` (execute many in parallel) |

```xml
<dependency>
    <groupId>com.highkeen.commons</groupId>
    <artifactId>commons-api-http-client-reactive</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

**Why this exists:** some screens and validations need data from APIs that are not known at compile time — e.g. "the allowed values for column *PLAN* come from `GET /plans?type={type}`, take `content.code`". The API definition is stored as data (`ApiConfigurationVO`, persisted via [`commons-dao-model`](dao.md#commons-dao-model) / [`ApiConfigurationDto`](dto.md#api-configuration-dtos)) and executed at runtime.

---

## Setup

Both classes are Spring `@Component`s in `com.highkeen.commons.http.client.reactive`. They need a `WebClient` bean — normally the load-balanced, token-relaying one from [`commons-security-reactive-api-client`](security.md#commons-security-reactive-api-client-webclient):

```java
@SpringBootApplication(scanBasePackages = {
        "com.example.myservice",
        "com.highkeen.commons.http.client.reactive",
        "com.highkeen.commons.reactive.client"})
public class MyServiceApplication { }
```

---

## Value objects

Package `com.highkeen.commons.http.client.reactive.vo`. All use Lombok `@SuperBuilder` + getters.

### `ApiConfigurationVO`

| Field | Type | Description |
|---|---|---|
| `url` | `String` | Absolute URL with `{placeholder}` path variables, e.g. `http://plan-service/api/v1/plans/{planType}` |
| `alias` | `String` | Display name |
| `pathVaraibles` | `List<PathVariableVO>` | Note the spelling |
| `queryParameters` | `List<QueryParameterVO>` | |
| `response` | `ResponseVO` | How to read the response. **Required.** |
| `httpMethod` | `String` | `GET` (default), `POST`, `PUT`, `PATCH` |
| `payload` | `Object` | ⚠️ Currently **not sent** — see [Limitations](#limitations) |

`static ApiConfigurationVOBuilder<?, ?> copy(ApiConfigurationVO)` — builder pre-filled from an existing config (does not copy `httpMethod`).

### `PathVariableVO`

| Field | Type | Description |
|---|---|---|
| `urlPlaceholder` | `String` | Name inside `{}` in the URL |
| `alias` | `String` | Display name |
| `info` | `Optional<String>` | Help text |
| `value` | `Object` | Value to substitute (`toString()` is used). Must not be `null`. |

### `QueryParameterVO`

| Field | Type | Description |
|---|---|---|
| `urlPlaceholder` | `String` | Query parameter name |
| `alias`, `info` | | as above |
| `required` | `boolean` | Informational |
| `value` | `Object` | A `Collection` is sent as a repeated parameter (`?id=1&id=2`) |

### `ResponseVO`

| Field | Type | Description |
|---|---|---|
| `type` | `String` | `ResponseType` name: `SIMPLE_COLLECTION`, `OBJECT`, `COMPLEX_COLLECTION` |
| `responseType` | `String` | `DataType` name (`STRING`, `LONG`, `DOUBLE`, `BOOLEAN`, ...). **Always required** (parsed even when unused). |
| `path` | `Optional<String>` | Path to extract from the JSON body. **Set `Optional.empty()` explicitly** when unused — `null` causes an NPE. |
| `properties` | `List<String>` | Informational (e.g. property names to display) |

### Response handling

| `type` | `path` | Result of `execute` | Error mapping |
|---|---|---|---|
| `OBJECT` / `COMPLEX_COLLECTION` | empty | `Mono<Map<String,Object>>` — the JSON object | 4xx/5xx → `HighkeenException` via [`ReactiveAPiExceptionHelper`](exception.md#reactive-client-error-mapping) |
| `OBJECT` / `COMPLEX_COLLECTION` | present | `Mono<Object>` — value at `path` | same |
| `SIMPLE_COLLECTION` | ignored | `Flux<?>` decoded with element type `List<responseType>` | Spring's default `WebClientResponseException` |

`path` uses **REST Assured / Groovy GPath** syntax (`io.restassured.path.json.JsonPath`), not Jayway JSONPath (`$.a.b`):

| JSON | `path` | Result |
|---|---|---|
| `{"content":[{"code":"PL1"},{"code":"PL2"}]}` | `content.code` | `["PL1","PL2"]` |
| `{"content":[{"code":"PL1","tags":["a","b"]}]}` | `content[0].tags` | `["a","b"]` |
| `{"data":{"total":42}}` | `data.total` | `42` |
| `{"content":[{"code":"PL1","active":true},{"code":"PL2","active":false}]}` | `content.findAll { it.active }.code` | `["PL1"]` |

---

## `HttpClientReactiveUtil`

```java
public Publisher<?> execute(ApiConfigurationVO apiConfigurationVO)
```

Builds the URL (substitutes path variables, appends query parameters), sends the request with the injected `WebClient` and decodes the response as described above. Cast the result to `Mono` or `Flux` depending on `response.type`.

### Example — single call, extract a field

```java
@Service
@RequiredArgsConstructor
class PlanLookupService {

    private final HttpClientReactiveUtil httpClient;

    @SuppressWarnings("unchecked")
    Mono<List<String>> planCodes(String planType) {
        ApiConfigurationVO api = ApiConfigurationVO.builder()
                .url("http://plan-service/api/v1/plans/type/{planType}")
                .alias("Plans by type")
                .pathVaraibles(List.of(PathVariableVO.builder()
                        .urlPlaceholder("planType")
                        .info(Optional.empty())
                        .value(planType)
                        .build()))
                .queryParameters(List.of(
                        QueryParameterVO.builder().urlPlaceholder("size").info(Optional.empty()).value(500).build(),
                        QueryParameterVO.builder().urlPlaceholder("status").info(Optional.empty())
                                .value(List.of("ACTIVE", "DRAFT")).build()))
                .response(ResponseVO.builder()
                        .type("OBJECT")
                        .responseType("STRING")
                        .path(Optional.of("content.code"))
                        .build())
                .build();

        // GET http://plan-service/api/v1/plans/type/RETAIL?size=500&status=ACTIVE&status=DRAFT
        return ((Mono<Object>) httpClient.execute(api)).map(v -> (List<String>) v);
    }
}
```

### Example — whole object

```java
ApiConfigurationVO api = ApiConfigurationVO.builder()
        .url("http://member-service/api/v1/members/{id}")
        .pathVaraibles(List.of(PathVariableVO.builder().urlPlaceholder("id").info(Optional.empty()).value(memberId).build()))
        .queryParameters(List.of())
        .response(ResponseVO.builder().type("OBJECT").responseType("STRING").path(Optional.empty()).build())
        .build();

Mono<Map<String, Object>> member = (Mono<Map<String, Object>>) httpClient.execute(api);
// 404 from member-service → Mono.error(HighkeenDataNotFoundException)
```

---

## `APIResponseAggregator`

Runs several configured APIs **in parallel** and returns one map keyed by your IDs. Typical use: load every look-up list a form needs in a single call.

```java
public Mono<Map<String, Object>> getResponse(List<ApiRequestWithIdentity> requests)
```

### Request objects

| Class | Fields |
|---|---|
| `ApiRequestWithIdentity` (`@Builder`) | `apiId` — key in the result map; `apiConfigurationVO` — the stored template; `apiRequestVO` — runtime values |
| `ApiRequestVO` (`@SuperBuilder`) | `apiId`; `Map<String, Object> pathVaraibles` (keyed by `urlPlaceholder`); `Map<String, List<Object>> queryParameters` (keyed by `urlPlaceholder`) |

For each request the aggregator copies the template, fills `value` on each `PathVariableVO` / `QueryParameterVO` from `ApiRequestVO`, executes it, and puts the result under `apiId` (a `Flux` result is collected to a `List`).

Requirements:

- `pathVaraibles` and `queryParameters` lists in the template must be **non-null** (use `List.of()`), and the corresponding maps in `ApiRequestVO` must be non-null whenever the lists are non-empty.
- Every path variable must have a value.
- Requests are always sent as **GET** (`copy` drops `httpMethod`).
- If any call fails, the whole `Mono` fails. A call that returns an empty body is left out of the map.

### Example — form look-ups

```java
@Service
@RequiredArgsConstructor
class EnrolmentFormService {

    private final APIResponseAggregator aggregator;
    private final ApiConfigurationRepository apiConfigs;   // your store of ApiConfigurationVO by id

    Mono<Map<String, Object>> lookups(String orgCode) {
        return Mono.zip(apiConfigs.get("PLANS_BY_ORG"), apiConfigs.get("RELATIONSHIPS"))
            .flatMap(t -> aggregator.getResponse(List.of(
                ApiRequestWithIdentity.builder()
                    .apiId("plans")
                    .apiConfigurationVO(t.getT1())               // url: http://plan-service/api/v1/orgs/{orgCode}/plans
                    .apiRequestVO(ApiRequestVO.builder()
                        .pathVaraibles(Map.of("orgCode", orgCode))
                        .queryParameters(Map.of("status", List.of("ACTIVE")))
                        .build())
                    .build(),
                ApiRequestWithIdentity.builder()
                    .apiId("relationships")
                    .apiConfigurationVO(t.getT2())               // no path vars / query params
                    .apiRequestVO(ApiRequestVO.builder()
                        .pathVaraibles(Map.of())
                        .queryParameters(Map.of())
                        .build())
                    .build())));
    }
}
```

Result:

```json
{
  "plans":         ["PL100231", "PL100232"],
  "relationships": ["SELF", "SPOUSE", "CHILD", "PARENT"]
}
```

---

## Limitations

- `payload` is never written to the request body, so `POST`/`PUT`/`PATCH` calls go out without a body. Use `WebClient` directly for writes.
- No custom headers per API; authentication comes from the injected `WebClient` filters.
- `SIMPLE_COLLECTION` responses decode each element as `List<responseType>` and skip `HighkeenException` mapping; prefer `OBJECT` + `path` for arrays wrapped in an object.

See [KNOWN-ISSUES](../KNOWN-ISSUES.md#http-client) for details.
