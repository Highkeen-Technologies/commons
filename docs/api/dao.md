# Data access (DAO)

**Parent module:** `commons-dao` (packaging `pom`). Pick the sub-module for your store:

| Store | Blocking | Reactive |
|---|---|---|
| Relational | [`commons-dao-jpa`](#commons-dao-jpa) | [`commons-dao-rdbms-reactive`](#commons-dao-rdbms-reactive) (R2DBC) |
| MongoDB | [`commons-dao-mongo-db`](#mongodb) | [`commons-dao-mongo-db-reactive`](#mongodb) |
| Elasticsearch | — | [`commons-dao-elastic-search`](#commons-dao-elastic-search) |

All base entities/documents share the same audit columns and soft-delete flag:

| Property | Column (JPA / R2DBC) | Filled by |
|---|---|---|
| `active` | `active` (default `true`) | you (soft delete) |
| `rowCreatedBy` | `created_by` | JPA: `AuditListener`; others: Spring Data `@CreatedBy`. The user comes from [`HighkeenAuditor`](#who-is-recorded--highkeenauditor) |
| `rowCreatedDate` | `created_date` (epoch millis) | as above |
| `rowLastUpdatedBy` | `updated_by` | as above |
| `rowLastUpdatedDate` | `updated_date` | as above |
| `rowLastModProcName` | `row_last_mod_proc_name` | JPA: `AuditUtil.getProcName()` |
| `rowVersionNbr` | `row_version_nbr` (`@Version`, JPA & R2DBC) | optimistic locking |

### Who is recorded — `HighkeenAuditor`

Package `com.highkeen.commons.dao.domain.audit` (`commons-dao-util`). Every store records the user the same way.

Blocking code (JPA, blocking MongoDB), `HighkeenAuditor.current()`, in this order:

1. [`AuditUtil`](base-util.md#auditutil), when set. Inside an Axon event handler this is the user who sent the original command ([Axon](axon.md)); batch jobs can set it themselves.
2. The logged-in user from Spring Security's `SecurityContextHolder`, i.e. a normal servlet request. With `commons-security`, this is the `preferred_username` claim. Anonymous users are ignored.
3. `"NA"` (`HighkeenAuditor.UNKNOWN_AUDITOR`).

Reactive code (R2DBC, reactive MongoDB, Elasticsearch), `HighkeenAuditor.reactiveAuditorAware()`: the authenticated user from the Reactor context, else `"NA"`.

Spring Security and Reactor are optional dependencies; without them that step is skipped.

```java
// A scheduled job with no logged-in user
AuditUtil.setCurrentUserId("PREMIUM_RECALC_JOB");
AuditUtil.setProcName("PREMIUM_RECALC");
try {
    policyRepository.saveAll(recalculated);   // created_by / updated_by = PREMIUM_RECALC_JOB
} finally {
    AuditUtil.clear();
}
```

Every base class requires you to implement `PK getKey()` (used by `equals`/`hashCode`).

> The `src/` folder directly under `commons-dao` contains an older copy of the JPA classes (`com.highkeen.commons.dao.*`). It is not compiled (the module is `pom` packaging); use `commons-dao-jpa`.

---

## commons-dao-util

Store-agnostic query helpers. Package `com.highkeen.commons.dao.domain.util`.

### `Criteria`

| Field | Description |
|---|---|
| `key` | Property path; dotted paths (`address.city`) are joined automatically in JPA |
| `operator` | `EQ`, `LIKE`, `NOT_NULL`, `IS_NULL`, `GT`, `LT`, `GTE`, `LTE`, `IN`, `NOT_IN`, `BTWN` |
| `value` | Operand (`List` for `IN`/`NOT_IN`, lower bound for `BTWN`) |
| `value1` | Upper bound for `BTWN` |

### `CriteriaListBuilder`

Fluent list builder.

```java
List<Criteria> criteria = CriteriaListBuilder.newInstance()
        .add(Operator.EQ, "status", "ACTIVE")
        .add(Operator.LIKE, "name", "gold")                       // case-insensitive %gold%
        .add(Operator.IN, "planType", List.of("RETAIL", "GROUP"))
        .add(Operator.BTWN, "rowCreatedDate", fromMillis, toMillis)
        .add(Operator.NOT_NULL, "approvedBy")
        .getFilterCriteria();
```

### `SortUtil`

| Method | Description |
|---|---|
| `static Order buildOrder(String field)` | `"name"` → asc, `"name asc"` → asc, `"name dsc"` → desc |
| `static Sort buildSort(List<String> fields)` | Combines several orders |

```java
Sort sort = SortUtil.buildSort(List.of("planType", "rowCreatedDate dsc"));
Pageable pageable = PageRequest.of(0, 20, sort);
```

Note the direction token is `dsc`, not `desc`.

---

## commons-dao-jpa

```xml
<dependency>
    <groupId>com.highkeen.commons</groupId>
    <artifactId>commons-dao-jpa</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

Package `com.highkeen.commons.dao.jpa`.

### Entity

```java
@Entity
@Table(name = "plan")
@Getter @Setter
public class PlanEntity extends AbstractBaseEntity<String> {
    @Id
    private String id;
    private String name;
    private String planType;

    @Override
    public String getKey() { return id; }
}
```

`AuditListener` (`@PrePersist` / `@PreUpdate`) fills the audit columns: the user from [`HighkeenAuditor`](#who-is-recorded--highkeenauditor) (so a plain `repository.save(...)` in a REST controller records the logged-in user), the process name from `AuditUtil.getProcName()` (default `"Manual"`). The listener is attached with `@EntityListeners` on `AbstractBaseEntity`, so it needs no Spring configuration.

### Repository — `AbstractBaseEntityRepository<T, ID>`

Extends `JpaRepository<T, ID>` and adds:

| Method | |
|---|---|
| `Page<T> findByActive(boolean status, Pageable)` | |
| `Long countByActive(Boolean status)` | |
| `Optional<T> findByIdAndActive(ID id, boolean status)` | Entity's id property must be named `id`. |
| `Page<T> findByIdInAndActive(List<ID> ids, boolean status, Pageable)` | |
| `Page<T> findAll(Specification<T>, Pageable)` / `List<T> findAll(Specification<T>)` | Requires the repository to also extend `JpaSpecificationExecutor<T>`. |

```java
public interface PlanRepository
        extends AbstractBaseEntityRepository<PlanEntity, String>, JpaSpecificationExecutor<PlanEntity> { }
```

### Criteria → `Specification`

| Class | Combines criteria with |
|---|---|
| `AbstractSpecificationImpl<T, ID>` | **OR** |
| `AbstractSpecificationForAndOperationImpl<T, ID>` | **AND** |

Both are abstract only so you can bind the type; an empty subclass is enough:

```java
public class PlanSpecification extends AbstractSpecificationForAndOperationImpl<PlanEntity, String> {
    public PlanSpecification(List<Criteria> criteria) { super(criteria); }
}

Page<PlanEntity> page = planRepository.findAll(
        new PlanSpecification(CriteriaListBuilder.newInstance()
                .add(Operator.EQ, "active", true)
                .add(Operator.LIKE, "name", search)
                .getFilterCriteria()),
        PageRequest.of(0, 20, SortUtil.buildSort(List.of("name"))));
```

Supported operators in JPA: `EQ`, `LIKE`, `IS_NULL`, `NOT_NULL`, `IN`, `NOT_IN`, `BTWN` (values must be `long`), `GT`, `LT` (values must be `Number`). `GTE`/`LTE` throw `IllegalArgumentException("not support yet")`. `IN`/`NOT_IN` compare values as strings.

---

## commons-dao-rdbms-reactive

R2DBC. Package `com.highkeen.commons.dao.rdbms.reactive`.

### Entity

```java
@Table("member")
@Getter @Setter
public class MemberEntity extends AbstractReactiveBaseEntity<String> {
    @Id
    private String id;
    private String name;
    private String planCode;

    @Override
    public String getKey() { return id; }
}
```

Audit columns use Spring Data `@CreatedBy`/`@CreatedDate`/... and are filled by R2DBC auditing. `R2DBCConfig` (auto-configuration) enables `@EnableR2dbcAuditing` with a bean `highkeenReactiveAuditorAware` (`HighkeenAuditor.reactiveAuditorAware()`): the authenticated user from the reactive security context, or `"NA"`. If your application already has `@EnableR2dbcAuditing`, the library's auditing backs off. To use a different auditor, declare your own `ReactiveAuditorAware` bean; it replaces the library's:

```java
@Bean
ReactiveAuditorAware<String> orgAwareAuditor() {
    return () -> UserMetaDataContextHolderReactive.getUserMetaData()
            .map(u -> u.getOrgCode() + "/" + u.getUserName());
}
```

### Repositories

| Interface | Methods |
|---|---|
| `AbstractBaseEntityReactiveRepository<T, ID>` | All of `R2dbcRepository<T, ID>` |
| `AbstractBaseEntityReactiveRepositoryCustom<T, ID>` | `Mono<Page<T>> findAllPaginated(Pageable)`, `Mono<Page<T>> findAllPaginated(Pageable, Criteria)`, `Mono<T> insert(T)` (always INSERT, even with an id set), `Flux<T> findAllByCriteriaWithFluxResponse(Criteria)`, `Flux<ID> findAllIds(Criteria)` |

`Criteria` here is **Spring's** `org.springframework.data.relational.core.query.Criteria`, not the `commons-dao-util` one.

Wire the custom fragment with Spring Data's `Impl` naming convention:

```java
public interface MemberRepositoryCustom
        extends AbstractBaseEntityReactiveRepositoryCustom<MemberEntity, String> { }

public class MemberRepositoryCustomImpl
        extends AbstractBaseEntityReactiveRepositoryCustomImpl<MemberEntity, String>
        implements MemberRepositoryCustom { }

public interface MemberRepository
        extends AbstractBaseEntityReactiveRepository<MemberEntity, String>, MemberRepositoryCustom { }
```

The `Impl` class must extend the base class **directly** with concrete type arguments — the entity class is resolved from the generic superclass.

```java
import static org.springframework.data.relational.core.query.Criteria.where;

Mono<Page<MemberEntity>> page = memberRepository.findAllPaginated(
        PageRequest.of(0, 50, Sort.by("name")),
        where("plan_code").is("PL123456").and("active").isTrue());

Mono<MemberEntity> saved = memberRepository.insert(newMember);   // id generated by SequenceGenerator beforehand
```

### `ProcessRequest` entity

Ready-made entity (`@Table`) for the bulk-upload pipeline: `id`, `prospectId`, `payload`, ... Extends `AbstractReactiveBaseEntity<String>`.

---

## MongoDB

### commons-dao-mongo-db-commons

| Class | Description |
|---|---|
| `AbstractBaseDocument<PK>` | Base document with audit fields (`@CreatedBy` etc.) and `active`. Package `com.highkeen.commons.dao.mongodb.domain`. |
| `MongoDBConfig` | Auto-configuration that declares a `MongoTransactionManager` (blocking driver) or `ReactiveMongoTransactionManager` (reactive driver) so `@Transactional` works. Off by default, because MongoDB transactions need a replica set: enable with `com.highkeen.commons.dao.mongodb.transactions.enabled=true`. |

The library doesn't switch on Mongo auditing (it would clash with an app that already does). Enable it in your app and use `HighkeenAuditor` so documents record users the same way as JPA:

```java
// blocking (commons-dao-mongo-db)
@Configuration
@EnableMongoAuditing(auditorAwareRef = "highkeenAuditorAware")
class MongoAuditConfig {
    @Bean AuditorAware<String> highkeenAuditorAware() { return HighkeenAuditor.auditorAware(); }
}

// reactive (commons-dao-mongo-db-reactive)
@Configuration
@EnableReactiveMongoAuditing(auditorAwareRef = "highkeenMongoAuditorAware")
class ReactiveMongoAuditConfig {
    @Bean ReactiveAuditorAware<String> highkeenMongoAuditorAware() { return HighkeenAuditor.reactiveAuditorAware(); }
}
```

Name the bean in `auditorAwareRef`: if the app also uses `commons-dao-rdbms-reactive`, there are two `ReactiveAuditorAware` beans.

### commons-dao-mongo-db (blocking)

`AbstractBaseDocumentRepository<T, ID>` — `Optional<T> findById(ID)`, `T save(T)`; implemented by `AbstractBaseDocumentRepositoryImpl<T, ID>` on top of `MongoTemplate`.

```java
@Document("claim")
@Getter @Setter
public class ClaimDocument extends AbstractBaseDocument<String> {
    @Id private String id;
    private String memberId;
    @Override public String getKey() { return id; }
}

@Repository
public class ClaimRepository extends AbstractBaseDocumentRepositoryImpl<ClaimDocument, String> { }
```

### commons-dao-mongo-db-reactive

| Interface | Methods |
|---|---|
| `AbstractBaseDocumentReactiveRepository<T, ID>` | All of `ReactiveMongoRepository<T, ID>` |
| `AbstractBaseDocumentReactiveRepositoryCustom<T, ID>` | `Mono<Page<T>> findAllPaginated(Pageable)` |

```java
public interface ClaimRepositoryCustom
        extends AbstractBaseDocumentReactiveRepositoryCustom<ClaimDocument, String> { }

public class ClaimRepositoryCustomImpl
        extends AbstractBaseDocumentReactiveRepositoryCustomImpl<ClaimDocument, String>
        implements ClaimRepositoryCustom { }

public interface ClaimRepository
        extends AbstractBaseDocumentReactiveRepository<ClaimDocument, String>, ClaimRepositoryCustom { }

Mono<Page<ClaimDocument>> page = claimRepository.findAllPaginated(PageRequest.of(0, 20));
```

---

## commons-dao-elastic-search

Package `com.highkeen.commons.dao.elasticsearch`. Reactive.

| Type | Description |
|---|---|
| `AbstractBaseDocument<PK>` | Same audit fields; dates mapped as `FieldType.Long`. |
| `AbstractBaseDocumentRepository<T, ID>` | `ReactiveSortingRepository<T, ID>` + `Mono<Long> countByActive(Boolean)` |
| `AbstractBaseDocumentRepositoryCustom<T, ID>` | `Mono<Page<T>> findAll(Pageable)` (match-all with total count) |
| `AbstractBaseDocumentRepositoryCustomImpl<T, ID>` | Implementation over `ReactiveElasticsearchOperations` |

Usage mirrors the reactive Mongo example (`XxxRepositoryCustomImpl extends AbstractBaseDocumentRepositoryCustomImpl<Doc, String>`).

To fill the audit fields, enable auditing in your app the same way: `@EnableReactiveElasticsearchAuditing(auditorAwareRef = "highkeenEsAuditorAware")` with a `ReactiveAuditorAware<String>` bean returning `HighkeenAuditor.reactiveAuditorAware()`.

---

## commons-dao-model

Persistence shapes for stored API configurations (see [HTTP client](http-client-reactive.md)). Package `com.highkeen.commons.dao.domain.model`.

| Class | Fields |
|---|---|
| `PathVariable` | `urlPlaceholder`, `alias`, `info` |
| `QueryParameter` | `urlPlaceholder`, `alias`, `info`, `required` |
| `Response` | `type`, `properties`, `path` |
