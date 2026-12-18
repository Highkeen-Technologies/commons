# Security

Keycloak / OAuth2 support for Highkeen services. Sub-modules of `commons-security-parent`, plus the audit-integration modules `commons-security-util` and `commons-security-util-reactive`.

| You need... | Servlet (Spring MVC) | Reactive (WebFlux) |
|---|---|---|
| Protect your endpoints with Keycloak JWTs | `commons-security` | `commons-reactive-security` |
| Read the current user | `UserMetaDataContextHolder` | `UserMetaDataContextHolderReactive` |
| Call other services with a token | `commons-security-api-client` (Feign) | `commons-security-reactive-api-client` (WebClient) |
| Put the JWT user on Axon commands/events | `commons-security-util` (automatic) | `commons-security-util-reactive` (`ReactiveAuditMetadata`) |
| Keycloak admin / authz clients | `commons-security-keycloak` | `commons-security-keycloak` |

All are Spring Boot auto-configuration: add the dependency and the beans below are created (see the [README](../../README.md#2-auto-configuration)). Each bean backs off when you declare your own of the same type.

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
| `scope: "openid email"` (or a JSON list) | `SCOPE_openid`, `SCOPE_email` |
| `realm_access.roles: ["CLAIM_APPROVER"]` | `CLAIM_APPROVER` (no `ROLE_` prefix) |
| `resource_access.policy-service.roles: ["policy:write"]` *(only clients listed in `resource-server-clients`)* | `policy:write` |

They also copy `preferred_username` into `sub` (`UsernameSubClaimAdapter`), so `Authentication.getName()` returns the username.

Because there is no `ROLE_` prefix, use `hasAuthority(...)`, not `hasRole(...)`:

```java
@PreAuthorize("hasAuthority('CLAIM_APPROVER')")
```

Missing claims are skipped, so a service-account token without `scope` or `realm_access` still authenticates (with fewer authorities). Duplicate authorities are removed. The mapping lives in `KeycloakRoles.authorities(claims, clients)` (`commons-security-config`) if you need it elsewhere.

---

## commons-security (servlet)

```xml
<dependency>
    <groupId>com.highkeen.commons</groupId>
    <artifactId>commons-security</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

`WebSecurityConfiguration` (auto-configuration, servlet web apps) provides:

- `SecurityFilterChain` — JWT resource server, every request authenticated.
- `WebSecurityCustomizer` — `ignore-paths` bypass the security filter chain entirely.
- `JwtDecoder` from `spring.security.oauth2.resourceserver.jwt.issuer-uri`, with `preferred_username` as `sub`. It reads the issuer's metadata at startup, so Keycloak must be reachable.
- `JwtAuthenticationConverter` that maps Keycloak roles (see above).
- `@EnableMethodSecurity(prePostEnabled, securedEnabled, jsr250Enabled)`.

It runs before Spring Boot's own security auto-configuration, so Boot's default login and filter chain back off. The filter chain needs a `JwtDecoder`: without `issuer-uri` (and without your own decoder) it is not created and Spring Boot's default security stays in place. Declare your own `SecurityFilterChain`, `JwtDecoder` or `JwtAuthenticationConverter` to replace one piece.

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

---

## commons-reactive-security (WebFlux)

```xml
<dependency>
    <groupId>com.highkeen.commons</groupId>
    <artifactId>commons-reactive-security</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

`SecurityConfig` (auto-configuration, reactive web apps; `@EnableWebFluxSecurity`, `@EnableReactiveMethodSecurity`) provides:

- `SecurityWebFilterChain` — JWT resource server; `ignore-paths` → `permitAll()`; everything else authenticated; CSRF disabled.
- `ReactiveJwtDecoder` from `spring.security.oauth2.resourceserver.jwt.issuer-uri`, with `preferred_username` as `sub`.
- `ReactiveJwtAuthenticationConverter` that maps Keycloak roles.

As in the servlet module, it runs before Spring Boot's security auto-configuration, needs a `ReactiveJwtDecoder` for the filter chain, and each bean can be replaced by your own.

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
| `ClientRegistrationRepository` present and `HighkeenSecurityContext.getCurrentIdentityType() == SYSTEM` | A client-credentials token for `default-client-registration-id`, cached and renewed 30 seconds before it expires |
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

`WebClientConfiguration` (auto-configuration) provides:

- `@LoadBalanced WebClient.Builder` (prototype: each injection point gets its own builder) using the application `ObjectMapper` (so `PageModule`/`Jdk8Module` apply) — service names like `http://member-service` resolve through Spring Cloud LoadBalancer.
- `WebClient` bean whose filter chooses the token:

| Situation | Token used |
|---|---|
| No client registration repository | Current user's JWT (`ServerBearerExchangeFilterFunction`) |
| Registration repository present and identity `SYSTEM` (see `ReactiveIdentity` below) | Client-credentials token for `default-client-registration-id`, cached and renewed 30 seconds before it expires |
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
                .onStatus(HttpStatusCode::isError, ReactiveApiExceptionHelper::errorDelegator)
                .bodyToMono(MemberDto.class);
    }
}
```

In reactive code, set the identity on the Reactor context with `ReactiveIdentity.asSystem(...)` (package `com.highkeen.commons.reactive.client.filter`). Unlike the thread-local `HighkeenSecurityContext`, it follows the pipeline across thread switches:

```java
// A scheduled job with no user: call as the service itself
Mono<MemberDto> member = ReactiveIdentity.asSystem(memberGateway.get(memberId));
Flux<ClaimDto> claims  = ReactiveIdentity.asSystem(claimGateway.findOpen());
```

When the Reactor context has no identity, the filter falls back to `HighkeenSecurityContext`, then to `USER`.

`DelegateFilterFunction` is the filter that switches between the two strategies; reuse it if you build your own `WebClient`.

---

## commons-security-keycloak

`KeycloakConfiguration` (auto-configuration) creates Keycloak beans from `KeyCloakSettings` (`com.highkeen.commons.security.keycloak.*`). It is active only when `host` is set, so services that never call the Keycloak admin API need no settings:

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

Built on the Keycloak Java client libraries 26.x (`keycloak-admin-client`, `keycloak-authz-client`; Jakarta REST / RESTEasy 6). These are versioned separately from the server and work with current Keycloak servers. `host` is the server root without a realm path, for example `https://auth.example.com`. For servers older than Keycloak 17, include the `/auth` context path: `https://auth.example.com/auth`.

`AuthzClient` is prototype-scoped, so each injection point gets its own client. The `Keycloak` admin client is a singleton and is closed when the application context shuts down.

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

Moved to [axon.md](axon.md). Audit information now travels as Axon 5 message metadata (`who`, `orgCode`, `userType`).
