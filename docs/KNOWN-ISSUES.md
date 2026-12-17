# Known issues

Open issues and limitations. The issues found while writing the API docs (exceptions, validators, `ExcelUtil`, security, HTTP client, rule engine, file storage, auditing) have been fixed and are covered by tests. The DAO base classes, the CSV parser and writer and the Keycloak clients are covered by tests too: JPA and R2DBC run against in-memory H2, Keycloak against a fake server, Mongo and Elasticsearch with mocked templates. See the module docs in [`docs/api`](api/) for the current behaviour.

---

## Build / structure

| Location | Issue |
|---|---|
| All modules | No Spring Boot auto-configuration, except the Axon audit setup in `commons-security-util`. Consumers must component-scan `com.highkeen.commons`. |
