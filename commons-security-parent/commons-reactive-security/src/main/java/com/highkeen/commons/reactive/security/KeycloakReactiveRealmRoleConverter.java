package com.highkeen.commons.reactive.security;

import java.util.Collection;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import com.highkeen.commons.security.KeycloakRoles;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import reactor.core.publisher.Flux;

/** Reactive variant of the servlet {@code KeycloakRealmRoleConverter}; see {@link KeycloakRoles}. */
@NoArgsConstructor
@AllArgsConstructor
public class KeycloakReactiveRealmRoleConverter implements Converter<Jwt, Flux<GrantedAuthority>> {

	private Collection<String> resourceServerClients;

	@Override
	public Flux<GrantedAuthority> convert(final Jwt jwt) {
		return Flux.fromIterable(KeycloakRoles.authorities(jwt.getClaims(), resourceServerClients))
				.map(SimpleGrantedAuthority::new);
	}
}
