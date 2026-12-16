package com.highkeen.commons.reactive.security;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.security.oauth2.server.resource.autoconfigure.OAuth2ResourceServerProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity.AuthorizeExchangeSpec;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoders;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.security.web.server.SecurityWebFilterChain;

import com.highkeen.commons.security.config.SecurityConfigProperty;

@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
public class SecurityConfig {
	
	@Autowired(required = false)
	private SecurityConfigProperty securityConfigProperty;

	@Bean
    SecurityWebFilterChain springWebFilterChain(ServerHttpSecurity http) {
		// Validate tokens through configured OpenID Provider
		http.oauth2ResourceServer(oauth2 -> oauth2
				.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));

		Optional<String[]> ignorePaths = Optional.ofNullable(securityConfigProperty)
				.map(SecurityConfigProperty::getIgnorePaths)
				.filter(Predicate.not(Set::isEmpty))
				.map(paths -> paths.stream().toArray(String[]::new));

		http.authorizeExchange((AuthorizeExchangeSpec spec) -> {
			ignorePaths.ifPresent(paths -> spec.pathMatchers(paths).permitAll());
			spec.anyExchange().authenticated();
		});

		http.csrf(ServerHttpSecurity.CsrfSpec::disable);
		return http.build();
    }
	
	private ReactiveJwtAuthenticationConverter jwtAuthenticationConverter() {
		ReactiveJwtAuthenticationConverter converter = new ReactiveJwtAuthenticationConverter();
		// Convert realm_access.roles claims to granted authorities, for use in access
		// decisions
		Collection<String> c= Optional.ofNullable(securityConfigProperty).map(SecurityConfigProperty::getResourceServerClients)
		.orElse(Collections.emptySet());
		converter.setJwtGrantedAuthoritiesConverter(new KeycloakReactiveRealmRoleConverter(c));
		return converter;
	}
	
	@Bean
	@Primary
	public ReactiveJwtDecoder jwtDecoderByIssuerUriPrimary(OAuth2ResourceServerProperties properties) {
		String issuerUri = properties.getJwt().getIssuerUri();
		NimbusReactiveJwtDecoder jwtDecoder = (NimbusReactiveJwtDecoder)ReactiveJwtDecoders.fromIssuerLocation(issuerUri);
		// Use preferred_username from claims as authentication name, instead of UUID subject
		jwtDecoder.setClaimSetConverter(new UsernameSubClaimAdapter());
		return jwtDecoder;
	}
}
