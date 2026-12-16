# Security

Keycloak / OAuth2 support for Highkeen services. Sub-modules of `commons-security-parent`, plus the audit-integration modules `commons-security-util` and `commons-security-util-reactive`.

| You need... | Servlet (Spring MVC) | Reactive (WebFlux) |
|---|---|---|
| Protect your endpoints with Keycloak JWTs | `commons-security` | `commons-reactive-security` |
| Read the current user | `UserMetaDataContextHolder` | `UserMetaDataContextHolderReactive` |
| Call other services with a token | `commons-security-api-client` (Feign) | `commons-security-reactive-api-client` (WebClient) |
| Fill `AuditEntry` from the JWT | `commons-security-util` | `commons-security-util-reactive` |
| Keycloak admin / authz clients | `commons-security-keycloak` | `commons-security-keycloak` |

All are wired through component scanning of `com.highkeen.commons` (see the [README](../../README.md#2-enable-component-scanning)).

---

## commons-security-config

Shared configuration and types. Package `com.highkeen.commons.security`.

### `SecurityConfigProperty` — `com.highkeen.commons.security.config.*`

| Property | Type | Used by |
|---|---|---|
| `ignore-paths` | `Set<String>` | Resource-server config: paths that need no token (Ant patterns). |
| `resource-server-clients` | `Set<String>` | Keycloak client IDs whose `resource_access.<client>.roles` become authorities. |
| `default-client-registration-id` | `String` | Spring OAuth2 client registration used for service-to-service (client-credentials) tokens. |
| `swagger-open-api-oauth-flow.authorization-url` / `.token-url` | `String` | Swagger/OpenAPI OAuth flow URLs. |

```yaml
com:
  highkeen:
    commons:
      security:
        config:
          ignore-paths: [/actuator/**, /v3/api-docs/**, /swagger-ui/**]
          resource-server-clients: [policy-service]
          default-client-registration-id: highkeen-service
```

### `UserMetaData`

Built from JWT claims:

| Field | Claim |
|---|---|
| `userType` | `userType` (custom claim, `UserType` name). `SYSTEM` if the token has `clientId`/`client_id` (service account). |
| `code` | `code` (custom, `List<String>`) — e.g. org codes the user belongs to |
| `orgCode` | `orgCode` |
| `userName` | `preferred_username` |
| `firstName` / `lastName` | `given_name` / `family_name` |
| `email` | `email` |
| `referralCode`, `groupId` | custom claims |

Add the custom claims (`userType`, `code`, `orgCode`, ...) in Keycloak with user-attribute protocol mappers.

### `UserType`

`OSS`, `SYSTEM`, `ORG`, `DOCTOR`, `AGENT`, `PROVIDER`, `MEMBER`, `ADMIN`, `RETAIL`.

### `HighkeenSecurityContext`

Inheritable thread-local identity switch used by the outbound clients.

| Method | |
|---|---|
| `setCurrentIdentityType(IdentityType)` / `getCurrentIdentityType()` | `USER` (relay the caller's token) or `SYSTEM` (use a client-credentials token). |
| `storeData(Map)` / `getStoreData()` | Arbitrary per-thread data. |

### `AccessTokenResponse`

Jackson-mapped token endpoint response (`access_token` → `getToken()`, `expires_in`, `refresh_token`, `token_type`, `id_token`, `scope`, ...).

---

## Role mapping

Both resource-server modules turn a Keycloak JWT into Spring authorities as follows:

| JWT content | Authority |
|---|---|
| `scope: "openid email"` | `SCOPE_openid`, `SCOPE_email` |
| `realm_access.roles: ["CLAIM_APPROVER"]` | `CLAIM_APPROVER` (no `ROLE_` prefix) |
| `resource_access.policy-service.roles: ["policy:write"]` *(only clients listed in `resource-server-clients`)* | `policy:write` |

They also copy `preferred_username` into `sub` (`UsernameSubClaimAdapter`), so `Authentication.getName()` returns the username.

Because there is no `ROLE_` prefix, use `hasAuthority(...)`, not `hasRole(...)`:

```java
@PreAuthorize("hasAuthority('CLAIM_APPROVER')")
```

> The token **must** contain `scope` and `realm_access` claims; otherwise the converter throws a `NullPointerException` and the request is rejected.

---

## commons-security (servlet)

```xml
<dependency>
    <groupId>com.highkeen.commons</groupId>
    <artifactId>commons-security</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

`WebSecurityConfiguration` provides:

- `SecurityFilterChain` (`@ConditionalOnMissingBean`) — JWT resource server, every request authenticated.
- `WebSecurityCustomizer` (`@ConditionalOnMissingBean`) — `ignore-paths` bypass the security filter chain entirely.
- `JwtDecoder` from `spring.security.oauth2.resourceserver.jwt.issuer-uri`.
- `@EnableMethodSecurity(prePostEnabled, securedEnabled, jsr250Enabled)`.

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: https://auth.example.com/realms/highkeen
```

```java
@RestController
@RequestMapping("/api/v1/claims")
class ClaimController {

    @PreAuthorize("hasAuthority('CLAIM_APPROVER')")
    @PostMapping("/{id}/approve")
    ClaimDto approve(@PathVariable String id) {
        UserMetaData user = UserMetaDataContextHolder.getUserMetaData();
        return claimService.approve(id, user.getUserName());
    }
}
```

### `UserMetaDataContextHolder`

| Static method | Returns |
|---|---|
| `getUserMetaData()` | `UserMetaData` of the current request |
| `requestedUserOrganizationCode()` | `Optional<List<String>>` — the user's `code` list if `userType == ORG`, else empty |
| `checkUserTypeIn(UserType[])` | `Boolean` |
| `isASystemUser()` | `Boolean` — true for service-account tokens |
| `isCurrentUserAllowedToExecuteOperationByUserType(UserType type, List<String> codes)` | `SYSTEM` users → always true. Otherwise: user type must equal `type`, **and** (if `codes` non-empty) the user's `code` list must contain one of `codes`; if `codes` is empty, only `OSS` is allowed. |

```java
// An ORG user may only read their own organisation's policies
List<String> orgCodes = UserMetaDataContextHolder.requestedUserOrganizationCode()
        .orElseThrow(() -> new HighkeenException(ExceptionMessage.UNAUTH.getErrorCd(), "Not an org user"));

if (!UserMetaDataContextHolder.isCurrentUserAllowedToExecuteOperationByUserType(UserType.ORG, List.of(policy.getOrgCode()))) {
    throw new HighkeenException(ExceptionMessage.UNAUTH.getErrorCd(), "Access denied");
}
```

### Other

- `CommonSettings` — empty `Map<String, List<ScopeVO>> scopeMap` bean if none exists.
- `resource.authorization.*` — `ActionType`, `IdentityTeminologyPrefix`, `ResourceOpsDTO`, `PolicyRoleMappingDTO`, `ScopeVO`. The Keycloak UMA classes `AuthzVerify` / `ResourceOperation` are commented out.

---

## commons-reactive-security (WebFlux)

```xml
<dependency>
    <groupId>com.highkeen.commons</groupId>
    <artifactId>commons-reactive-security</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

`SecurityConfig` (`@EnableWebFluxSecurity`, `@EnableReactiveMethodSecurity`) provides:

- `SecurityWebFilterChain` — JWT resource server; `ignore-paths` → `permitAll()`; everything else authenticated; CSRF disabled.
- `ReactiveJwtDecoder` from `spring.security.oauth2.resourceserver.jwt.issuer-uri`, with `preferred_username` as `sub`.

```java
@RestController
class MemberController {

    @PreAuthorize("hasAuthority('MEMBER_READ')")
    @GetMapping("/api/v1/members/me")
    Mono<MemberDto> me() {
        return UserMetaDataContextHolderReactive.getUserMetaData()
                .flatMap(user -> memberService.findByEmail(user.getEmail()));
    }
}
```

### `UserMetaDataContextHolderReactive`

Same methods as the servlet holder, returning `Mono`:

| Static method | Returns |
|---|---|
| `getUserMetaData()` | `Mono<UserMetaData>` |
| `requestedUserOrganizationCode()` | `Mono<List<String>>` (empty `Mono` if not an ORG user) |
| `checkUserTypeIn(UserType[])` | `Mono<Boolean>` |
| `isASystemUser()` | `Mono<Boolean>` |
| `isCurrentUserAllowedToExecuteOperationByUserType(UserType, List<String>)` | `Mono<Boolean>` |

```java
public Mono<PolicyDto> getPolicy(String id) {
    return policyRepository.findById(id)
        .filterWhen(p -> UserMetaDataContextHolderReactive
                .isCurrentUserAllowedToExecuteOperationByUserType(UserType.ORG, List.of(p.getOrgCode())))
        .switchIfEmpty(Mono.error(new HighkeenDataNotFoundException("ERR-01", "Policy not found")))
        .map(policyMapper::toDto);
}
```

---

## commons-security-api-client (Feign)

Adds a Feign `RequestInterceptor` that sets `Authorization: Bearer <token>`:

| Situation | Token used |
|---|---|
| No `ClientRegistrationRepository` bean | The current request's JWT (relay) |
| `ClientRegistrationRepository` present and `HighkeenSecurityContext.getCurrentIdentityType() == SYSTEM` | A fresh client-credentials token for `default-client-registration-id` (fetched on every call, no caching) |
| `ClientRegistrationRepository` present, identity `USER`/unset | The current request's JWT (relay) |

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          highkeen-service:
            provider: keycloak
            client-id: policy-service
            client-secret: ${POLICY_SERVICE_SECRET}
            authorization-grant-type: client_credentials
        provider:
          keycloak:
            token-uri: https://auth.example.com/realms/highkeen/protocol/openid-connect/token
com.highkeen.commons.security.config.default-client-registration-id: highkeen-service
```

```java
@FeignClient(name = "member-service", path = "/api/v1/members")
interface MemberClient {
    @GetMapping("/{id}") MemberDto get(@PathVariable String id);
}

// From a scheduled job (no user): switch to the service identity
HighkeenSecurityContext.setCurrentIdentityType(IdentityType.SYSTEM);
try {
    MemberDto m = memberClient.get(memberId);
} finally {
    HighkeenSecurityContext.setCurrentIdentityType(IdentityType.USER);
}
```

---

## commons-security-reactive-api-client (WebClient)

`WebClientConfiguration` provides:

- `@LoadBalanced WebClient.Builder` using the application `ObjectMapper` (so `PageModule`/`Jdk8Module` apply) — service names like `http://member-service` resolve through Spring Cloud LoadBalancer.
- `WebClient` bean whose filter chooses the token:

| Situation | Token used |
|---|---|
| No client registration repository | Current user's JWT (`ServerBearerExchangeFilterFunction`) |
| Registration repository present, `HighkeenSecurityContext` identity = `SYSTEM` | Client-credentials token for `default-client-registration-id` |
| Registration repository present, otherwise | Current user's JWT |

```java
@Service
@RequiredArgsConstructor
class MemberGateway {
    private final WebClient webClient;

    Mono<MemberDto> get(String id) {
        return webClient.get()
                .uri("http://member-service/api/v1/members/{id}", id)
                .retrieve()
                .onStatus(HttpStatusCode::isError, ReactiveAPiExceptionHelper::errorDeligator)
                .bodyToMono(MemberDto.class);
    }
}
```

> `HighkeenSecurityContext` is thread-local and Reactor may switch threads, so setting `SYSTEM` identity in reactive code is unreliable. For background reactive jobs, prefer a dedicated `WebClient` configured with Spring's `ServerOAuth2AuthorizedClientExchangeFilterFunction`.

`DelegeteFilterFunction` is the filter that switches between the two strategies; reuse it if you build your own `WebClient`.

---

## commons-security-keycloak

`KeyclockConfiguration` creates Keycloak beans from `KeyCloakSettings` (`com.highkeen.commons.security.keycloak.*`):

| Bean | Description |
|---|---|
| `AuthzClient` | Keycloak Authorization Services client (UMA / permission checks). |
| `Keycloak` | Admin client (password grant with `username`/`password`). |

```yaml
com.highkeen.commons.security.keycloak:
  host: https://auth.example.com
  realm: highkeen
  client-id: admin-cli
  client-secret: ${KEYCLOAK_CLIENT_SECRET}
  username: ${KEYCLOAK_ADMIN_USER}
  password: ${KEYCLOAK_ADMIN_PASSWORD}
```

```java
@Autowired Keycloak keycloak;

UserRepresentation user = new UserRepresentation();
user.setUsername("asha@example.com");
user.setEmail("asha@example.com");
user.setEnabled(true);
user.setAttributes(Map.of("userType", List.of("MEMBER")));
keycloak.realm("highkeen").users().create(user);
```

---

## Audit integration

### commons-security-util (servlet + Axon)

| Class | Description |
|---|---|
| `AuditEntryProviderImpl` | `AuditEntryProvider` that reads the user from `UserMetaDataContextHolder` (`ANONYMOUS` on failure). ⚠️ `orgCode` is hard-coded to `ORG-321`. |
| `SecurityDeligationConfiguration` | Registers the provider with `AuditEntry`, adds `AuditEntityRegisterInterceptor` to all Axon event processors, and declares a `SimpleQueryBus`. |
| `AuditEntityRegisterInterceptor` | For events extending `AuditableAbstractEvent`, sets `AuditUtil.setCurrentUserId(event.getAuditEntry().getWho())` so JPA projections get the original user in `created_by` / `updated_by`. |

```java
// In a servlet controller
commandGateway.sendAndWait(new CreatePlanCommand(id, name, AuditEntry.getCurrentUser()));
```

### commons-security-util-reactive

| Class | Description |
|---|---|
| `ReactiveAuditEntityProvider.getCurrentAuditEntity()` | `Mono<AuditEntry>` from the reactive security context; falls back to `ANONYMOUS`. |
| `SecurityDeligationConfigurationReactive` | Registers any `AuditEntryProvider` bean with `AuditEntry`. |

```java
return ReactiveAuditEntityProvider.getCurrentAuditEntity()
        .flatMap(audit -> Mono.fromFuture(commandGateway.send(new CreatePlanCommand(id, name, audit))));
```
