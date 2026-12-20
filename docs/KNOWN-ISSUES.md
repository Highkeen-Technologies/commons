# Known issues

Open issues and limitations. The issues found while writing the API docs (exceptions, validators, `ExcelUtil`, security, HTTP client, rule engine, file storage, auditing) have been fixed and are covered by tests. The DAO base classes, the CSV parser and writer and the Keycloak clients are covered by tests too: JPA and R2DBC run against in-memory H2, Keycloak against a fake server, Mongo and Elasticsearch with mocked templates. See the module docs in [`docs/api`](api/) for the current behaviour.

---

## Open

| Location | Issue |
|---|---|
| Jackson | None in this library: it uses Jackson 3 (`tools.jackson`) and Spring Boot's `JsonMapper`. Two third-party clients still use Jackson 2 internally: the Keycloak client libraries (`commons-security-keycloak`) and the Elasticsearch Java client (`commons-dao-elastic-search`). They bring `com.fasterxml.jackson.core:jackson-databind` 2.x but register no Spring beans. |
