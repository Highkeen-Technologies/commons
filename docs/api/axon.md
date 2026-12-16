# Axon 5 integration (audit & validation)

**Modules:** `commons-security-util` (Spring MVC) and `commons-security-util-reactive` (WebFlux), built against **Axon Framework 5.1.2**, the version [OpenDCB](https://github.com/Highkeen-Technologies/opendcb) uses.

> This library does **not** configure an event store, token store, sagas or a command bus. Those come from your service, normally through OpenDCB. Commons only adds Highkeen-specific behaviour on top: who did what, and command validation.

---

## How audit information flows

Audit data travels as **message metadata**, not as fields on your commands and events. Payloads stay plain records.

```
HTTP request (JWT) ──► command  metadata: who, orgCode, userType
                          │
                          ▼  (Axon copies the keys onto every event the handler appends)
                       event    metadata: who, orgCode, userType  ──► stored with the event (OpenDCB metadata_json)
                          │
                          ▼
                 event handler  @MetadataValue("who") / AuditUtil.getCurrentUserId()
```

| Key (`AuditMetadata`) | Value | Source JWT claim |
|---|---|---|
| `WHO` = `"who"` | user name, or `"ANONYMOUS"` | `preferred_username` |
| `ORG_CODE` = `"orgCode"` | organisation code (omitted when absent) | `orgCode` |
| `USER_TYPE` = `"userType"` | `UserType` name, e.g. `MEMBER`, `SYSTEM` (omitted when absent) | `userType`, or `SYSTEM` for client-credential tokens |

`AuditMetadata` (in `commons-security-config`, package `com.highkeen.commons.security.audit`) holds these constants, plus `of(UserMetaData)` and `anonymous()`. It has no framework dependency.

---

## Spring MVC services (`commons-security-util`)

```xml
<dependency>
    <groupId>com.highkeen.commons</groupId>
    <artifactId>commons-security-util</artifactId>
    <version>${highkeen-commons.version}</version>
</dependency>
<dependency>
    <groupId>org.axonframework.extensions.spring</groupId>
    <artifactId>axon-spring-boot-starter</artifactId>
</dependency>
<!-- optional: enables command validation -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

Import the Axon BOM so all Axon artifacts share one version:

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.axonframework</groupId>
            <artifactId>axon-framework-bom</artifactId>
            <version>5.1.2</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

This module uses **Spring Boot auto-configuration**, so no component scanning is needed. With Axon on the classpath you get:

| Bean | Type | What it does |
|---|---|---|
| `auditMetadataCommandDispatchInterceptor` | `AuditMetadataCommandDispatchInterceptor` | Adds `who` / `orgCode` / `userType` from the servlet `SecurityContextHolder` to every dispatched command. Keys already on the command are kept, so a batch job can set its own `who`. Without a JWT authentication it uses `ANONYMOUS`. |
| `auditCorrelationDataProvider` | `SimpleCorrelationDataProvider(who, orgCode, userType)` | Copies those keys from a command onto every event appended while handling it. Axon's own `correlationId` / `causationId` are still added. |
| `auditUtilEventHandlerInterceptor` | `AuditUtilEventHandlerInterceptor` | While an event handler runs, sets `AuditUtil.getCurrentUserId()` to the event's `who`, so JPA projections audited by [`commons-dao-jpa`](dao.md#commons-dao-jpa) record the user who caused the event. It restores the previous value afterwards. |
| `commandBeanValidationInterceptor` | Axon `BeanValidationInterceptor` | Rejects commands that break Jakarta Bean Validation constraints before they reach a handler. Active only when a `ValidatorFactory` bean exists (`spring-boot-starter-validation`). |

Every bean is `@ConditionalOnMissingBean`: declare one with the same name or type to replace it.

### Example

```java
public record RegisterMember(@NotBlank String memberId, @NotBlank String name) {}

public record MemberRegistered(@EventTag String memberId, String name) {}

@RestController
class MemberController {
    private final CommandGateway commandGateway;

    @PostMapping("/members")
    String register(@RequestBody RegisterMember command) {
        // who/orgCode/userType are added from the JWT automatically
        return commandGateway.send(command).resultAs(String.class).join();
    }
}

@Component
class MemberHandlers {

    @CommandHandler
    String handle(RegisterMember command, EventAppender appender) {
        appender.append(new MemberRegistered(command.memberId(), command.name()));   // inherits audit metadata
        return command.memberId();
    }

    @EventHandler
    void on(MemberRegistered event, @MetadataValue(AuditMetadata.WHO) String who) {
        // write the projection; AuditUtil.getCurrentUserId() is also "who" here
    }
}
```

Setting the user explicitly (scheduled jobs, message consumers):

```java
commandGateway.send(command, Metadata.with(AuditMetadata.WHO, "nightly-renewal-job"));
```

---

## WebFlux services (`commons-security-util-reactive`)

In WebFlux the user lives in the **Reactor context**, not on the thread, so no interceptor can read it. Attach it when sending, using `ReactiveAuditMetadata.current()`:

```java
@PostMapping("/members")
Mono<String> register(@RequestBody RegisterMember command) {
    return ReactiveAuditMetadata.current()                      // Mono<Map<String,String>>, never empty
            .flatMap(audit -> Mono.fromFuture(
                    commandGateway.send(command, Metadata.from(audit)).resultAs(String.class)));
}
```

`current()` falls back to `AuditMetadata.anonymous()` when there is no JWT. Copying the keys onto events also needs the `auditCorrelationDataProvider` bean. It is auto-configured when `commons-security-util` is on the classpath; otherwise declare it yourself:

```java
@Bean
CorrelationDataProvider auditCorrelationDataProvider() {
    return new SimpleCorrelationDataProvider(AuditMetadata.KEYS.toArray(String[]::new));
}
```

---

## Errors from command handlers

Throw `HighkeenException` subclasses from handlers as usual. There is no distributed command bus, so the exception reaches the caller (possibly wrapped by `CompletableFuture`), and the global handlers map it to the right HTTP status by walking the cause chain. See [`HighkeenReactiveExceptionHandler`](util.md#highkeenreactiveexceptionhandler).

## Verified behaviour

`HighkeenAxonAutoConfigurationTest` (in `commons-security-util`) boots Spring Boot 4.2 with Axon 5.1.2 and checks that:

- a JWT user ends up on both the command and the event
- `AuditUtil` holds the user inside the event handler
- explicit metadata wins, and a missing user becomes `ANONYMOUS`
- an invalid command is rejected before its handler runs
