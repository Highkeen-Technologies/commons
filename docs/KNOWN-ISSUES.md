# Known issues

Open issues and limitations. The issues found while writing the API docs (exceptions, validators, `ExcelUtil`, security, HTTP client, rule engine, file storage) have been fixed and are covered by tests. See the module docs in [`docs/api`](api/) for the current behaviour.

---

## Auditing

| Location | Issue | Workaround |
|---|---|---|
| `AuditListener` (`commons-dao-jpa`) | Reads the user from `AuditUtil`. Only the Axon event-handler interceptor (`commons-security-util`) fills `AuditUtil`, so entities saved directly from a servlet request get `"NA"` as `rowCreatedBy` / `rowLastUpdatedBy`. | Call `AuditUtil.setCurrentUserId(...)` (for example in a servlet filter) before saving, and set it back to `null` afterwards (the holder is inheritable thread-local). |

## API naming

These names contain typos. Rename them before the first non-snapshot release, since renaming later breaks users.

| Name | Module |
|---|---|
| `FileStorageProvider.getInsatnce()` | `commons-file-storage-processor` |
| `FileStorage.createOuputStream(...)` | `commons-file-storage-processor` |
| `DelegeteFilterFunction` | `commons-security-reactive-api-client` |
| `ReactiveAPiExceptionHelper.errorDeligator(...)` | `commons-api-client-exception-handler-reactive` |

## Build / structure

| Location | Issue |
|---|---|
| All modules | No Spring Boot auto-configuration, except the Axon audit setup in `commons-security-util`. Consumers must component-scan `com.highkeen.commons`. |
| Tests | DAO base classes and criteria builders (JPA, Mongo, Elasticsearch, R2DBC), the CSV parser and writer, and the Keycloak admin client have no tests. |
