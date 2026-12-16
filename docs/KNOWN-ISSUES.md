# Known issues

Behaviour found while writing the API docs that differs from what the API name or signature suggests. Each entry gives the location, the effect, and a workaround until it is fixed.

---

## Exceptions

| Location | Issue | Workaround |
|---|---|---|
| `HighkeenDataNotFoundException`, `HighkeenInvalidOperationException`, `HighkeenOperationLockedException`, `HighkeenInternalErrorException` — constructor `(errorCd, message, cause)` | Calls `super(message, cause)`, so `errorCd` is lost and responses have `"code": null`. | Use the `(errorCd, message)` constructor, or `initCause` after construction. |
| `HttpStatusMap` | `HighkeenInvalidOperationException` and `HighkeenInternalErrorException` are not mapped; both return 400. An internal error arguably should be 500. | Throw a plain `RuntimeException` if you need 500. |

## Validators (`commons-base-util`)

| Location | Issue | Workaround |
|---|---|---|
| `StringValidator` | When the regex doesn't match, the value is still returned; only `null` is rejected. So `PAN` and `EMAIL` never reject malformed values. | Validate format yourself (`Pattern.matches`). |
| `EmailValidator` | Pattern is double-escaped (`\\\\b...`), so it would not match real emails even if enforced. | — |
| `LongDataTypeValidator` | Accepts `Double` instances as-is, **throws** for `Long`/`Integer` instances, returns `false` (not an exception) for unparsable strings. | Pass strings; treat a `Boolean` result as failure. |
| `DoubleDataTypeValidator` | Returns `false` for unparsable strings instead of throwing. | Treat a `Boolean` result as failure. |
| `DateDataTypeValidator` | Default pattern `dd-mm-yyyy` uses `mm` (minutes). | Always set `Field.format`, e.g. `dd-MM-yyyy`. |
| `CurrencyValidator` | Requires the currency symbol in the input (`NumberFormat.getCurrencyInstance`). | Use `DOUBLE` for plain numbers. |
| `AuditUtil.setUserActivity` | Stores the proc name instead of the argument. | Don't rely on `getUserActivity()`. |

## Utilities

| Location | Issue | Workaround |
|---|---|---|
| `ExcelUtil.getColumns` | Sheet selection inverted: an empty name calls `getSheet(null)` (NPE); a non-empty name reads sheet 0. | Pass any non-empty name to read the first sheet. |
| `AddressUtil.domainApisToDtos` | `filter(List::isEmpty)` is inverted — non-empty input returns an empty list. | Map with `domainApiToDto` yourself. |
| `MongoCounterUtil` | Database name hard-coded to `fettle`. | — |
| `commons-util`, `commons-util-reactive` vs `commons-base-util` | `commons-util` re-declares `com.highkeen.commons.util.{AuditUtil,FileUtil,JsonUtil,Pair,YamlPropertySourceFactory,VerificationURLConfiguration}` and `commons-util-reactive` re-declares `JsonUtil`, with the same fully-qualified names as `commons-base-util` — which both modules depend on. Whichever jar is first on the classpath wins, so changes to one copy may silently not apply. | Keep the copies identical, or delete the duplicates from `commons-util*`. |

## Security

| Location | Issue | Workaround |
|---|---|---|
| `KeycloakRealmRoleConverter`, `KeycloakReactiveRealmRoleConverter` | NPE if the JWT has no `scope` or no `realm_access` claim (e.g. some service-account tokens). | Make sure Keycloak includes both claims. |
| `AuditEntryProviderImpl` | `orgCode` hard-coded to `ORG-321`. | Provide your own `AuditEntryProvider` bean. |
| `R2DBCConfig` | Auditor hard-coded to `"codeflow"`. | Declare your own `@Primary ReactiveAuditorAware` (different bean name). |
| `FeignClientConfiguration` | Fetches a new client-credentials token on every call (no caching); error message names the wrong property. | — |
| `HighkeenSecurityContext` in reactive code | Thread-local; Reactor may run the request on a different thread, so `SYSTEM` identity may not be seen by `DelegeteFilterFunction`. | Use a dedicated OAuth2 client-credentials `WebClient` for background jobs. |

## HTTP client

| Location | Issue | Workaround |
|---|---|---|
| `HttpClientReactiveUtil.execute` | `payload` is never sent (empty `if` with a TODO). | Use `WebClient` directly for write calls. |
| `ApiConfigurationVO.copy` | Doesn't copy `httpMethod`, so `APIResponseAggregator` always sends GET. | — |
| `ResponseVO.path` | `null` → NPE; must be `Optional.empty()`. | Always set it. |
| Path variables | A `null` value → NPE (`Collectors.toMap`). | Validate inputs before calling. |
| `APIResponseAggregator.populate` | NPE if template lists are `null` or the `ApiRequestVO` maps are `null`. | Use `List.of()` / `Map.of()`. |
| `SIMPLE_COLLECTION` | Decodes each element as `List<T>` and has no `onStatus` error mapping. | Prefer `OBJECT` + `path`. |

## Rule engine

| Location | Issue | Workaround |
|---|---|---|
| `MVELParser` | Any expression error evaluates to `false` (only logged). A typo makes a rule silently fail. | Unit-test each rule expression. |
| `ReactiveRuleParser.parseAction` | For non-`Map` input/output the expression isn't executed. | Use `Map`s. |
| `ReactiveRuleParser.parseCondition` | Logs input and context at INFO on every evaluation (can leak PII into logs). | Raise the logger level for `com.highkeen.commons.rule.engine.helper`. |
| `ReactiveDSLParser` | Unknown `$(namespace.x)` → `NoSuchElementException`. | Register a resolver for each namespace you use. |
| `ReactiveInferenceEngine` | Mutates `RuleCondition.status`; sharing cached `RuleCondition` objects across concurrent runs races. | Create new instances in `getRuleConditions()`. |

## File storage

| Location | Issue | Workaround |
|---|---|---|
| `FileSystemStorageImpl.read` | Returns `null`. | Use `readAsInputStream`. |
| `FileStorageProvider` | `AMAZONS3` throws `RuntimeException`. | — |
| `ExcelFileWriterImpl` | `Integer`, `Long`, `BigDecimal` values are written as blank cells. | Convert to `Double`/`String`. |
| `ExcelParserImpl` | Special-cases a column named `MOBILE_NO`; other numeric IDs become `Double` (e.g. `9.87654321E9`). | Format such columns as text in Excel. |

## Build / structure

| Location | Issue |
|---|---|
| `commons-dao/src` | Legacy JPA classes that aren't compiled (parent is `pom` packaging). Safe to delete. |
| `commons-util/.../FtpWatcher.java`, `util/ftp/*`, `commons-security/.../AuthzVerify.java`, `ResourceOperation.java` | Fully commented-out code. |
| All modules | No Spring Boot auto-configuration; consumers must component-scan `com.highkeen.commons`. |
