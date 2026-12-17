package com.highkeen.commons.security;

import java.util.Collection;
import java.util.List;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** Maps Keycloak scopes, realm roles and selected client roles to authorities (see {@link KeycloakRoles}). */
@NoArgsConstructor
@AllArgsConstructor
@Slf4j
public class KeycloakRealmRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

	private Collection<String> resourceServerClients;

	@Override
	public Collection<GrantedAuthority> convert(final Jwt jwt) {
		List<String> authorities = KeycloakRoles.authorities(jwt.getClaims(), resourceServerClients);
		log.debug("authorities {}", authorities);
		return authorities.stream().<GrantedAuthority>map(SimpleGrantedAuthority::new).toList();
	}
}
