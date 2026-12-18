# Known issues

Open issues and limitations. The issues found while writing the API docs (exceptions, validators, `ExcelUtil`, security, HTTP client, rule engine, file storage, auditing) have been fixed and are covered by tests. The DAO base classes, the CSV parser and writer and the Keycloak clients are covered by tests too: JPA and R2DBC run against in-memory H2, Keycloak against a fake server, Mongo and Elasticsearch with mocked templates. See the module docs in [`docs/api`](api/) for the current behaviour.

---

## Open

| Location | Issue |
|---|---|
| Jackson | The library uses Jackson 2 (`com.fasterxml.jackson`) and brings in `spring-boot-jackson2`, so Spring Boot auto-configures a Jackson 2 `ObjectMapper` next to its default Jackson 3 `JsonMapper`. `spring-boot-jackson2` is deprecated in Spring Boot 4. `PageModule`, `JsonUtil`, `JsonValidator` and the load-balanced `WebClient.Builder` should move to Jackson 3 (`tools.jackson`) before Spring Boot drops Jackson 2. |
