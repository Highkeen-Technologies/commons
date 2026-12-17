# Known issues

Open issues and limitations. The issues found while writing the API docs (exceptions, validators, `ExcelUtil`, security, HTTP client, rule engine, file storage, auditing) have been fixed and are covered by tests. See the module docs in [`docs/api`](api/) for the current behaviour.

---

## Build / structure

| Location | Issue |
|---|---|
| All modules | No Spring Boot auto-configuration, except the Axon audit setup in `commons-security-util`. Consumers must component-scan `com.highkeen.commons`. |
| Tests | DAO base classes and criteria builders (JPA, Mongo, Elasticsearch, R2DBC), the CSV parser and writer, and the Keycloak admin client have no tests. |
