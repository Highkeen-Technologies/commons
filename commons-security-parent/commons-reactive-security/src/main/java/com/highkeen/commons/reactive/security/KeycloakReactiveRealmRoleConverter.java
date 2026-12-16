package com.highkeen.commons.reactive.security;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.CollectionUtils;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import reactor.core.publisher.Flux;

@NoArgsConstructor
@AllArgsConstructor
public class KeycloakReactiveRealmRoleConverter implements Converter<Jwt, Flux<GrantedAuthority>> {
	
	private Collection<String> resourceServerClients;
	
	@Override
	@SuppressWarnings("unchecked")
	public Flux<GrantedAuthority> convert(Jwt jwt) {
		final Map<String, Object> realmAccess = (Map<String, Object>) jwt.getClaims().get("realm_access");
		final List<String> scopes=Optional.ofNullable(jwt.getClaims().get("scope").toString())
		.map(String::trim)
		.map(s->s.split("\\s+"))
		.map(Arrays::asList).orElse(Collections.emptyList());
		
		var stream=Stream.concat(scopes.stream().map(s->"SCOPE_"+s),((List<String>) realmAccess.get("roles")).stream());
		
		
		if(!CollectionUtils.isEmpty(resourceServerClients)) {
			Map<String, Object> resourceAccess=(Map<String, Object>)jwt.getClaims().get("resource_access");
			var resourceRoles=resourceAccess
			.entrySet()
			.stream()
			.filter(entry-> resourceServerClients.contains(entry.getKey()))
			.map(entry->{
				Map<String, Object> data=(Map<String, Object>)entry.getValue();
				List<String> permissions=(List<String>) data.get("roles");
				return permissions;
			})
			.flatMap(Collection::stream);
			
			stream=Stream.concat(stream, resourceRoles);
			
		}
		
		return Flux.fromIterable(stream
				.map(SimpleGrantedAuthority::new).collect(Collectors.toList()));
	}
}

