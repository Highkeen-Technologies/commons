package com.highkeen.commons.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class KeycloakRolesTest {

	@Test
	void combinesScopesRealmRolesAndSelectedClientRoles() {
		Map<String, Object> claims = Map.of(
				"scope", "openid profile",
				"realm_access", Map.of("roles", List.of("MEMBER")),
				"resource_access", Map.of(
						"plan-service", Map.of("roles", List.of("plan:read", "MEMBER")),
						"other-service", Map.of("roles", List.of("other:write"))));

		assertThat(KeycloakRoles.authorities(claims, List.of("plan-service")))
				.containsExactly("SCOPE_openid", "SCOPE_profile", "MEMBER", "plan:read");
	}

	@Test
	void missingClaimsGiveNoAuthoritiesInsteadOfFailing() {
		assertThat(KeycloakRoles.authorities(Map.of(), List.of("plan-service"))).isEmpty();
		assertThat(KeycloakRoles.authorities(Map.of("scope", "openid"), null)).containsExactly("SCOPE_openid");
		assertThat(KeycloakRoles.authorities(Map.of("realm_access", Map.of()), null)).isEmpty();
		assertThat(KeycloakRoles.authorities(Map.of("resource_access", Map.of("plan-service", Map.of())),
				List.of("plan-service"))).isEmpty();
	}

	@Test
	void scopeMayBeAList() {
		assertThat(KeycloakRoles.authorities(Map.of("scope", List.of("openid", "email")), null))
				.containsExactly("SCOPE_openid", "SCOPE_email");
	}
}
