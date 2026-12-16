# Core API (Axon CQRS & audit)

**Module:** `commons-core-api` (depends on `commons-dto`, `commons-generator`; Axon 4.13 `axon-modelling`, `axon-mongo`, `axon-spring`)

```xml
<dependency>
    <groupId>com.highkeen.commons</groupId>
    <artifactId>commons-core-api</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

Package root: `com.highkeen.commons.coreapi`

---

## Axon configuration

Active when Axon is on the classpath (`@ConditionalOnClass(AxonConfiguration.class)`) and `com.highkeen.commons.coreapi.config` is component-scanned.

### `ApplicationAxonConfig`

| Bean / action | Description |
|---|---|
| `MongoTemplate axonMongoTemplate(MongoClient)` | Axon's Mongo template on the client's default database. |
| `TokenStore tokenStore(...)` | `MongoTokenStore` — tracking processor tokens stored in Mongo. |
| `SagaStore<?> sagaStore(...)` | `MongoSagaStore`. |
| XStream allow-list | Allows `org.springframework.**` and `com.highkeen.**` types to be (de)serialized. |
| Command bus interceptors | Registers `CommonMessageHandlerWrapperInterceptor` and Axon's `BeanValidationInterceptor` (JSR-380 validation of command payloads). |

Requires a `MongoClient` bean (Spring Boot's Mongo starter) and an `XStream` bean (Axon's default XStream serializer).

### `CommonMessageHandlerWrapperInterceptor`

Wraps any exception thrown by a command handler into `CommandExecutionException(message, cause, details = cause)`. Because the original exception travels as *details*, it survives distributed command buses, and the [reactive error handler](util.md#highkeenreactiveexceptionhandler) can map a `HighkeenException` to its HTTP status.

### `HighkeenEventHandlerInterceptor`

Logs every handled event payload. Not registered automatically:

```java
@Autowired
void registerEventLogging(EventProcessingConfigurer configurer) {
    configurer.registerDefaultHandlerInterceptor((cfg, name) -> new HighkeenEventHandlerInterceptor());
}
```

---

## Auditable commands & events

Package `com.highkeen.commons.coreapi.domain.api`.

| Class | Description |
|---|---|
| `AuditableAbstractCommand` | Base command carrying an `AuditEntry` (`getAuditEntry()`). |
| `AuditableAbstractEvent` | Base `Serializable` event carrying an `AuditEntry`. [`AuditEntityRegisterInterceptor`](security.md#audit-integration) copies `auditEntry.who` into `AuditUtil` before event handlers run. |
| `ProcessRequestBaseCommand` | `AuditableAbstractCommand` + `@TargetAggregateIdentifier String id`. |
| `ProcessRequestEvent` | Event for the bulk-upload pipeline: `id`, `params`, `fileName`, `uri`, `status`, `steps`, `processRequestDataSourceType`, `prospectId`. |

### Example — command, event and aggregate

```java
@Getter
public class CreatePlanCommand extends AuditableAbstractCommand {
    @TargetAggregateIdentifier
    private final String planId;
    @NotBlank
    private final String name;

    public CreatePlanCommand(String planId, String name, AuditEntry auditEntry) {
        super(auditEntry);
        this.planId = planId;
        this.name = name;
    }
}

@Getter
public class PlanCreatedEvent extends AuditableAbstractEvent {
    private final String planId;
    private final String name;

    public PlanCreatedEvent(AuditEntry auditEntry, String planId, String name) {
        super(auditEntry);
        this.planId = planId;
        this.name = name;
    }
}

@Aggregate
public class PlanAggregate {
    @AggregateIdentifier private String planId;

    @CommandHandler
    public PlanAggregate(CreatePlanCommand cmd) {
        if (cmd.getName().length() > 100) {
            // reaches the client as HTTP 400 {"code":"ERR-10", ...}
            throw new HighkeenException(ExceptionMessage.VALIDATION_FAILED.getErrorCd(), "Name too long");
        }
        AggregateLifecycle.apply(new PlanCreatedEvent(cmd.getAuditEntry(), cmd.getPlanId(), cmd.getName()));
    }

    @EventSourcingHandler
    void on(PlanCreatedEvent e) { this.planId = e.getPlanId(); }

    protected PlanAggregate() { }
}
```

Sending it from a reactive controller:

```java
@PostMapping("/plans")
Mono<String> create(@RequestBody CreatePlanRequest req) {
    return ReactiveAuditEntityProvider.getCurrentAuditEntity()     // from commons-security-util-reactive
        .flatMap(audit -> Mono.fromFuture(commandGateway.send(
                new CreatePlanCommand(SequenceGenerator.getInstance().nextId(), req.getName(), audit))));
}
```

---

## Models

Package `com.highkeen.commons.coreapi.domain.api.model`.

### `AuditEntry`

| Field | Type | |
|---|---|---|
| `who` | `String` | User name |
| `when` | `LocalDateTime` | UTC |
| `belongs` | `String` | |
| `orgCode` | `String` | |

| Static method | Description |
|---|---|
| `setAuditEntryProvider(AuditEntryProvider)` | Registers the provider (done automatically by the `commons-security-util*` modules). |
| `getCurrentUser()` | Entry from the provider, or `ANONYMOUS` / `NA` if none registered. |
| `getDefaultCurrentUser()` | Always the `ANONYMOUS` entry. |

```java
AuditEntry audit = AuditEntry.getCurrentUser();   // servlet apps with commons-security-util
```

### `AuditEntryProvider`

```java
public interface AuditEntryProvider { AuditEntry getCurrentEntity(); }
```

Implement it to source audit info from somewhere other than the JWT:

```java
@Component
class BatchAuditEntryProvider implements AuditEntryProvider {
    public AuditEntry getCurrentEntity() {
        return AuditEntry.builder().who("BATCH").orgCode("SYSTEM")
                         .when(LocalDateTime.now(ZoneOffset.UTC)).build();
    }
}
```

### `Address`, `Tag`

`Address{ id, Map<String,Object> addressDetails, AddressType addressType }`, `Tag{ key, value }`.

---

## Utilities

Package `com.highkeen.commons.coreapi.util`.

### `AddressUtil`

| Method | |
|---|---|
| `AddressDto domainApiToDto(Address)` | |
| `Address dtoToDomainApi(AddressDto)` | |
| `List<AddressDto> domainApisToDtos(List<Address>)` | ⚠️ currently always returns an empty list for non-empty input — map element-wise with `domainApiToDto` instead. |
| `List<Address> dtosToDomainApis(List<AddressDto>)` | Null-safe. |

```java
List<Address> addresses = AddressUtil.dtosToDomainApis(request.getAddresses());
List<AddressDto> dtos = addresses.stream().map(AddressUtil::domainApiToDto).toList();
```

### `MongoCounterUtil`

`@Component`, active when the Mongo driver is present. Atomic counters via `findOneAndUpdate($inc, upsert)`.

| Method | Collection | Description |
|---|---|---|
| `Integer getNextSequence(String name)` | `counters` | Increments and returns the counter; creates it at 1 if missing. |
| `void createSequence(String name, int digits)` | `configuration` | Creates a counter starting at `10^(digits-1) + 1` (e.g. 6 → 100001). |
| `Long nextSequence(String name)` | `configuration` | Increments and returns a counter created with `createSequence`. |

```java
// once, at setup
mongoCounterUtil.createSequence("POLICY_NUMBER", 8);          // starts at 10000001

// per policy
String policyNo = CodePrefix.POLICY_NUMBER + mongoCounterUtil.nextSequence("POLICY_NUMBER"); // "PN10000002"
```

> ⚠️ The database name is hard-coded to `fettle`.

### Other

| Class | Description |
|---|---|
| `GetRandomNumber.getSixDigitRandomNumberString()` | Zero-padded 6-digit random string (OTPs). Uses `java.util.Random`; prefer `SecureRandom` for security-sensitive OTPs. |
| `AbstractMapper<T, R>` | `R converFromDtoToVO(T t)` — mapper contract. |
| `QuerySummaryDataFlag` | Inheritable thread-local `Boolean` (`setValue` / `getValue`) to signal summary vs. full projections in query handlers. |
| `ProgressStatus` | `DRAFT`, `IN_REVIEW`. |
