package com.highkeen.commons.security;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reads Spring Security authority names from Keycloak token claims. Every claim is optional, so tokens without
 * {@code scope}, {@code realm_access} or {@code resource_access} (e.g. some service-account tokens) simply contribute
 * no authorities instead of failing.
 */
public final class KeycloakRoles {

	private KeycloakRoles() {
	}

	/**
	 * @param claims                the token claims
	 * @param resourceServerClients clients whose {@code resource_access} roles are included; may be {@code null}
	 * @return {@code SCOPE_<scope>} for each scope, then realm roles, then the selected clients' roles (no duplicates)
	 */
	public static List<String> authorities(Map<String, Object> claims, Collection<String> resourceServerClients) {
		Set<String> authorities = new LinkedHashSet<>();
		Object scope = claims.get("scope");
		if (scope instanceof String text && !text.isBlank()) {
			for (String s : text.trim().split("\\s+")) {
				authorities.add("SCOPE_" + s);
			}
		} else if (scope instanceof Collection<?> scopes) {
			scopes.forEach(s -> authorities.add("SCOPE_" + s));
		}
		authorities.addAll(roles(claims.get("realm_access")));
		if (resourceServerClients != null && claims.get("resource_access") instanceof Map<?, ?> resourceAccess) {
			resourceAccess.forEach((client, access) -> {
				if (resourceServerClients.contains(client)) {
					authorities.addAll(roles(access));
				}
			});
		}
		return new ArrayList<>(authorities);
	}

	private static List<String> roles(Object access) {
		if (access instanceof Map<?, ?> map && map.get("roles") instanceof Collection<?> roles) {
			return roles.stream().map(String::valueOf).toList();
		}
		return List.of();
	}
}
