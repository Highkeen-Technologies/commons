# Highkeen Commons

Shared Java libraries used by Highkeen microservices: exceptions and error handling, validation, persistence base classes (JPA, R2DBC, MongoDB, Elasticsearch), Keycloak/OAuth2 security, a reactive HTTP client, a reactive rule engine, file parsing/writing, Axon 5 audit integration and ID/code generators.

| | |
|---|---|
| **Group ID** | `com.highkeen.commons` |
| **Version** | `0.1.0-SNAPSHOT` |
| **Java** | 21 |
| **Spring Boot** | 4.2.0 (parent POM) |
| **Spring Cloud** | 2026.0.0 |
| **Axon Framework** | 5.1.2 (matches [OpenDCB](https://github.com/Highkeen-Technologies/opendcb)) |

---

## Contents

- [Modules](#modules)
- [Dependency graph](#dependency-graph)
- [Building](#building)
- [Using a module in your service](#using-a-module-in-your-service)
- [Configuration properties](#configuration-properties)
- [API documentation](#api-documentation)
- [Known issues](#known-issues)
- [Releasing to Maven Central](#releasing-to-maven-central)
- [License](#license)

---

## Modules

| Module (artifactId) | Purpose | Docs |
|---|---|---|
| `commons-exception` | `HighkeenException` hierarchy, error codes, HTTP status mapping, `ResponseMessage` | [exception.md](docs/api/exception.md) |
| `commons-base-util` | Data-type validators, `DateUtil`, `JsonUtil`, `Pair`, Jackson `Page` deserializer, YAML property source | [base-util.md](docs/api/base-util.md) |
| `commons-util` | Servlet (Spring MVC) utilities: global exception handlers, `CommonUtil`, `ExcelUtil`, base64 file helper, JDBC type setters | [util.md](docs/api/util.md) |
| `commons-util-reactive` | WebFlux global error handler (`HighkeenReactiveExceptionHandler`) | [util.md](docs/api/util.md#commons-util-reactive) |
| `commons-dto` | Shared DTOs and enums (`PageRequest`, `AddressDto`, `ProcessStep`, `Status`, ...) | [dto.md](docs/api/dto.md) |
| `commons-generator` | Snowflake-style `SequenceGenerator`, `CodeGenerationUtil`, bill numbers, code prefixes | [generator.md](docs/api/generator.md) |
| `commons-dao` (parent) | Persistence base classes — see sub-modules below | [dao.md](docs/api/dao.md) |
| &nbsp;&nbsp;`commons-dao-util` | `Criteria`, `CriteriaListBuilder`, `SortUtil` | [dao.md](docs/api/dao.md#commons-dao-util) |
| &nbsp;&nbsp;`commons-dao-jpa` | `AbstractBaseEntity`, `AbstractBaseEntityRepository`, criteria → JPA `Specification` | [dao.md](docs/api/dao.md#commons-dao-jpa) |
| &nbsp;&nbsp;`commons-dao-rdbms-reactive` | R2DBC base entity, repository and paginated custom repository | [dao.md](docs/api/dao.md#commons-dao-rdbms-reactive) |
| &nbsp;&nbsp;`commons-dao-mongo-db-commons` | Mongo `AbstractBaseDocument`, transaction manager | [dao.md](docs/api/dao.md#mongodb) |
| &nbsp;&nbsp;`commons-dao-mongo-db` | Blocking Mongo repository base | [dao.md](docs/api/dao.md#mongodb) |
| &nbsp;&nbsp;`commons-dao-mongo-db-reactive` | Reactive Mongo repository base with pagination | [dao.md](docs/api/dao.md#mongodb) |
| &nbsp;&nbsp;`commons-dao-elastic-search` | Reactive Elasticsearch document/repository base | [dao.md](docs/api/dao.md#commons-dao-elastic-search) |
| &nbsp;&nbsp;`commons-dao-model` | Persistence models for API configuration (`PathVariable`, `QueryParameter`, `Response`) | [dao.md](docs/api/dao.md#commons-dao-model) |
| `commons-security-parent` | Security — see sub-modules below | [security.md](docs/api/security.md) |
| &nbsp;&nbsp;`commons-security-config` | `SecurityConfigProperty`, `UserMetaData`, `UserType`, `HighkeenSecurityContext` | [security.md](docs/api/security.md#commons-security-config) |
| &nbsp;&nbsp;`commons-security` | Servlet OAuth2 resource server (Keycloak roles), `UserMetaDataContextHolder` | [security.md](docs/api/security.md#commons-security-servlet) |
| &nbsp;&nbsp;`commons-reactive-security` | WebFlux OAuth2 resource server, `UserMetaDataContextHolderReactive` | [security.md](docs/api/security.md#commons-reactive-security-webflux) |
| &nbsp;&nbsp;`commons-security-api-client` | Feign interceptor that relays the user token or fetches a service token | [security.md](docs/api/security.md#commons-security-api-client-feign) |
| &nbsp;&nbsp;`commons-security-reactive-api-client` | Load-balanced `WebClient` with token relay / client-credentials | [security.md](docs/api/security.md#commons-security-reactive-api-client-webclient) |
| &nbsp;&nbsp;`commons-security-keycloak` | Keycloak admin client and `AuthzClient` beans | [security.md](docs/api/security.md#commons-security-keycloak) |
| `commons-security-util` | Axon 5 auto-configuration: audit metadata on commands/events, command validation | [axon.md](docs/api/axon.md) |
| `commons-security-util-reactive` | `ReactiveAuditMetadata` for sending Axon commands from WebFlux | [axon.md](docs/api/axon.md#webflux-services-commons-security-util-reactive) |
| `commons-api-http-client-reactive-vo` | Value objects describing an external API call (`ApiConfigurationVO`, ...) | [http-client-reactive.md](docs/api/http-client-reactive.md) |
| `commons-api-http-client-reactive` | `HttpClientReactiveUtil` and `APIResponseAggregator` (configuration-driven API calls) | [http-client-reactive.md](docs/api/http-client-reactive.md) |
| `commons-api-client-exception-handler-reactive` | Maps downstream HTTP error bodies back into `HighkeenException`s | [exception.md](docs/api/exception.md#reactive-client-error-mapping) |
| `commons-rule-engine-reactive` | MVEL-based reactive rule engine with pluggable DSL keyword resolvers | [rule-engine.md](docs/api/rule-engine.md) |
| `commons-file-storage-processor` | Reactive CSV/Excel parsers and writers, file storage on local disk or AWS S3 | [file-storage.md](docs/api/file-storage.md) |

---

## Dependency graph

Internal (Highkeen) dependencies of each module, taken from the POMs:

| Module | Depends on |
|---|---|
| `commons-exception` | — |
| `commons-dto` | — |
| `commons-base-util` | `commons-exception` |
| `commons-generator` | `commons-base-util` |
| `commons-util` | `commons-dto`, `commons-base-util`, `commons-exception` |
| `commons-util-reactive` | `commons-dto`, `commons-base-util`, `commons-exception` |
| `commons-rule-engine-reactive` | `commons-dto`, `commons-base-util`, `commons-exception`, `commons-generator` |
| `commons-file-storage-processor` | `commons-exception` |
| `commons-api-client-exception-handler-reactive` | `commons-exception` |
| `commons-api-http-client-reactive-vo` | `commons-base-util` |
| `commons-api-http-client-reactive` | `commons-dto`, `commons-base-util`, `commons-exception`, `commons-api-http-client-reactive-vo`, `commons-api-client-exception-handler-reactive` |
| `commons-dao-jpa` | `commons-dao-util`, `commons-util` |
| other `commons-dao-*` | `commons-dao-util` (Mongo modules also `commons-dao-mongo-db-commons`) |
| `commons-security` | `commons-security-config`, `commons-security-keycloak`, `commons-dto` |
| other `commons-security-*` (under `commons-security-parent`) | `commons-security-config` |
| `commons-security-util` | `commons-security`, `commons-base-util` |
| `commons-security-util-reactive` | `commons-reactive-security`, `commons-exception` |

---

## Building

Requires JDK 21 and Maven 3.9+.

```bash
# Build and install every module into your local Maven repository
mvn clean install

# Build a single module and the modules it depends on
mvn -pl commons-api-http-client-reactive -am clean install

# Skip tests
mvn clean install -DskipTests
```

---

## Using a module in your service

### 1. Add the dependency

Import the parent's versions with a BOM-style `dependencyManagement` entry, or reference modules directly:

```xml
<dependency>
    <groupId>com.highkeen.commons</groupId>
    <artifactId>commons-exception</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

Pick **either** the servlet or the reactive flavour of a feature — not both:

| Feature | Servlet (Spring MVC) | Reactive (WebFlux) |
|---|---|---|
| Global error handler | `commons-util` | `commons-util-reactive` |
| Resource-server security | `commons-security` | `commons-reactive-security` |
| Outbound auth for service calls | `commons-security-api-client` (Feign) | `commons-security-reactive-api-client` (WebClient) |
| Axon 5 audit metadata ([axon.md](docs/api/axon.md)) | `commons-security-util` (automatic) | `commons-security-util-reactive` (`ReactiveAuditMetadata`) |

### 2. Enable component scanning

Apart from `commons-security-util` (see below), the libraries **do not ship Spring Boot auto-configuration** (`AutoConfiguration.imports`). Their `@Component` / `@Configuration` classes are only picked up if your application scans the `com.highkeen.commons` package:

```java
@SpringBootApplication(scanBasePackages = {
        "com.highkeen.myservice",
        "com.highkeen.commons"          // or narrower, e.g. "com.highkeen.commons.http.client.reactive"
})
public class MyServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MyServiceApplication.class, args);
    }
}
```

Scanning only the sub-packages you need avoids pulling in configuration you did not ask for. `commons-security-util` needs no scanning: its Axon setup is Spring Boot auto-configuration that activates when Axon is on the classpath.

### 3. Typical stacks

**Reactive microservice with R2DBC and Keycloak**

```xml
commons-exception
commons-util-reactive
commons-reactive-security
commons-security-reactive-api-client
commons-dao-rdbms-reactive
```

**Servlet microservice with JPA and Feign**

```xml
commons-exception
commons-util
commons-security
commons-security-api-client
commons-dao-jpa
```

---

## Configuration properties

| Prefix | Class | Module |
|---|---|---|
| `com.highkeen.commons.security.config` | `SecurityConfigProperty` | `commons-security-config` |
| `com.highkeen.commons.security.keycloak` | `KeyCloakSettings` | `commons-security-keycloak` |
| `com.highkeen.commons.file.storage` | `FileStorageProviderConfig` | `commons-file-storage-processor` |
| `spring.security.oauth2.resourceserver.jwt.issuer-uri` | (Spring Boot) | `commons-security`, `commons-reactive-security` |

Full example:

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: https://auth.example.com/realms/highkeen

com:
  highkeen:
    commons:
      security:
        config:
          ignore-paths:
            - /actuator/**
            - /v3/api-docs/**
          resource-server-clients:          # Keycloak clients whose resource_access roles become authorities
            - policy-service
          default-client-registration-id: highkeen-service   # needed only for service-to-service tokens
        keycloak:
          host: https://auth.example.com
          realm: highkeen
          client-id: admin-cli
          client-secret: ${KEYCLOAK_CLIENT_SECRET}
          username: ${KEYCLOAK_ADMIN_USER}
          password: ${KEYCLOAK_ADMIN_PASSWORD}
      file:
        storage:
          provider: FILESYSTEM              # or S3 (s3.bucket, s3.prefix, s3.region; needs software.amazon.awssdk:s3)
          uri: /var/data/uploads
```

---

## API documentation

Per-module reference with usage examples lives in [`docs/api/`](docs/api/README.md):

1. [Exceptions & error handling](docs/api/exception.md)
2. [Base utilities & validators](docs/api/base-util.md)
3. [Servlet & reactive utilities](docs/api/util.md)
4. [DTOs](docs/api/dto.md)
5. [Generators](docs/api/generator.md)
6. [Axon 5 integration (audit & validation)](docs/api/axon.md)
7. [Data access (DAO)](docs/api/dao.md)
8. [Security](docs/api/security.md)
9. [Reactive HTTP client](docs/api/http-client-reactive.md)
10. [Reactive rule engine](docs/api/rule-engine.md)
11. [File storage & processing](docs/api/file-storage.md)

---

## Known issues

Open issues and limitations (API names to fix before 1.0, audit gaps, missing tests) are listed in [docs/KNOWN-ISSUES.md](docs/KNOWN-ISSUES.md).

---

## Releasing to Maven Central

Releases are published to Maven Central under `com.highkeen.commons`, with the same setup as [OpenDCB](https://github.com/Highkeen-Technologies/opendcb):

- Every module publishes its jar, sources jar and javadoc jar, all GPG-signed.
- The published POMs are flattened: versions are resolved and there is no parent, so consumers don't inherit `spring-boot-starter-parent`.
- Uploads go through the Central Publisher Portal and **wait for manual review** at [central.sonatype.com](https://central.sonatype.com) before going live, because a published version can never be changed or removed.

**Release with GitHub Actions** ([`.github/workflows/release.yml`](.github/workflows/release.yml)): push a tag such as `v0.1.0`, or run the workflow manually with a version. It sets that version, builds, runs the tests, signs and uploads. The repository needs the secrets `GPG_PRIVATE_KEY`, `GPG_PASSPHRASE`, `CENTRAL_USERNAME` and `CENTRAL_PASSWORD`. Afterwards, bump the `-SNAPSHOT` version on `main` yourself.

**Release from a workstation** (requires a `central` server entry with a Portal user token in `~/.m2/settings.xml`, and a GPG key in `gpg-agent` or `MAVEN_GPG_PASSPHRASE`):

```bash
mvn versions:set -DnewVersion=0.1.0 -DgenerateBackupPoms=false
mvn clean deploy -P release
```

Everyday builds (`mvn clean install`) skip signing.

---

## License

Licensed under the [Apache License, Version 2.0](LICENSE).
