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
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

**Why this exists:** some screens and validations need data from APIs that are not known at compile time — e.g. "the allowed values for column *PLAN* come from `GET /plans?type={type}`, take `content.code`". The API definition is stored as data (`ApiConfigurationVO`, persisted via [`commons-dao-model`](dao.md#commons-dao-model) / [`ApiConfigurationDto`](dto.md#api-configuration-dtos)) and executed at runtime.

---

## Setup

Both classes are Spring `@Component`s in `com.highkeen.commons.http.client.reactive`. They need a `WebClient` bean — normally the load-balanced, token-relaying one from [`commons-security-reactive-api-client`](security.md#commons-security-reactive-api-client-webclient):

```java
@SpringBootApplication(scanBasePackages = {
        "com.highkeen.myservice",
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
| `pathVariables` | `List<PathVariableVO>` | Values for the `{placeholder}`s in `url` |
| `queryParameters` | `List<QueryParameterVO>` | |
| `response` | `ResponseVO` | How to read the response. **Required.** |
| `httpMethod` | `String` | `GET` (default), `POST`, `PUT`, `PATCH` |
| `payload` | `Object` | Request body, serialized as JSON. Sent for every method except `GET`; `null` = no body. |

`toBuilder()` — builder pre-filled with every field of an existing config (also on `PathVariableVO` and `QueryParameterVO`).

### `PathVariableVO`

| Field | Type | Description |
|---|---|---|
| `urlPlaceholder` | `String` | Name inside `{}` in the URL |
| `alias` | `String` | Display name |
| `info` | `Optional<String>` | Help text |
| `value` | `Object` | Value to substitute, URL-encoded (`A&B 1` becomes `A%26B%201`). A `null` value fails with `IllegalArgumentException: Missing value for path variable 'x'`. |

### `QueryParameterVO`

| Field | Type | Description |
|---|---|---|
| `urlPlaceholder` | `String` | Query parameter name |
| `alias`, `info` | | as above |
| `required` | `boolean` | When `value` is `null`: a required parameter fails with `IllegalArgumentException`, an optional one is left out of the URL. |
| `value` | `Object` | URL-encoded. A `Collection` is sent as a repeated parameter (`?id=1&id=2`). |

### `ResponseVO`

| Field | Type | Description |
|---|---|---|
| `type` | `String` | `ResponseType` name: `SIMPLE_COLLECTION`, `OBJECT`, `COMPLEX_COLLECTION` |
| `responseType` | `String` | `DataType` name (`STRING`, `LONG`, `DOUBLE`, `BOOLEAN`, ...): the element type of a `SIMPLE_COLLECTION`. Other types ignore it. |
| `path` | `Optional<String>` | Path to extract from the JSON body. `null` and `Optional.empty()` both mean "whole body". |
| `properties` | `List<String>` | Informational (e.g. property names to display) |

### Response handling

| `type` | `path` | Result of `execute` | Error mapping |
|---|---|---|---|
| `OBJECT` / `COMPLEX_COLLECTION` | empty | `Mono<Map<String,Object>>` — the JSON object | 4xx/5xx → `HighkeenException` via [`ReactiveApiExceptionHelper`](exception.md#reactive-client-error-mapping) |
| `OBJECT` / `COMPLEX_COLLECTION` | present | `Mono<Object>` — value at `path` | same |
| `SIMPLE_COLLECTION` | ignored | `Flux<?>` — the elements of a JSON array body (`["GOLD","SILVER"]` → `"GOLD"`, `"SILVER"`), typed by `responseType` | same |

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

Builds the URL (substitutes and URL-encodes path variables, appends query parameters), sends the request with the injected `WebClient`, with `payload` as the JSON body for non-`GET` methods, and decodes the response as described above. Cast the result to `Mono` or `Flux` depending on `response.type`.

A missing path variable or required query parameter, or a missing `response.type`, throws `IllegalArgumentException` from `execute` itself, before any request is sent.

### Example — create with a body

```java
ApiConfigurationVO create = ApiConfigurationVO.builder()
        .url("http://member-service/api/v1/orgs/{orgCode}/members")
        .httpMethod("POST")
        .pathVariables(List.of(PathVariableVO.builder().urlPlaceholder("orgCode").info(Optional.empty()).value(orgCode).build()))
        .payload(Map.of("name", "Asha", "plan", "GOLD"))
        .response(ResponseVO.builder().type("OBJECT").path(Optional.of("id")).build())
        .build();

Mono<Object> newId = (Mono<Object>) httpClient.execute(create);
```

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
                .pathVariables(List.of(PathVariableVO.builder()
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
        .pathVariables(List.of(PathVariableVO.builder().urlPlaceholder("id").info(Optional.empty()).value(memberId).build()))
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
| `ApiRequestVO` (`@SuperBuilder`) | `apiId`; `Map<String, Object> pathVariables` (keyed by `urlPlaceholder`); `Map<String, List<Object>> queryParameters` (keyed by `urlPlaceholder`) |

For each request the aggregator copies the template, fills `value` on each `PathVariableVO` / `QueryParameterVO` from `ApiRequestVO`, executes it, and puts the result under `apiId` (a `Flux` result is collected to a `List`).

Requirements:

- `null` lists in the template and `null` maps in `ApiRequestVO` are treated as empty.
- Every path variable must have a value; a missing one fails the whole `Mono` with `IllegalArgumentException`.
- Each request uses the template's `httpMethod` and `payload`.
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
                        .pathVariables(Map.of("orgCode", orgCode))
                        .queryParameters(Map.of("status", List.of("ACTIVE")))
                        .build())
                    .build(),
                ApiRequestWithIdentity.builder()
                    .apiId("relationships")
                    .apiConfigurationVO(t.getT2())               // no path vars / query params
                    .apiRequestVO(ApiRequestVO.builder()
                        .pathVariables(Map.of())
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

- No custom headers per API; authentication comes from the injected `WebClient` filters.
- The body is always JSON; form or multipart payloads need `WebClient` directly.
