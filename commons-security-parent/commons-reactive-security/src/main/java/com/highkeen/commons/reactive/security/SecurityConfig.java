package com.highkeen.commons.reactive.security;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication.Type;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.security.oauth2.server.resource.autoconfigure.OAuth2ResourceServerProperties;
import org.springframework.context.annotation.Bean;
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

/**
 * Auto-configuration that protects a WebFlux application with Keycloak JWTs: every exchange needs a valid token,
 * except {@code com.highkeen.commons.security.config.ignore-paths}. Realm roles and the roles of
 * {@code resource-server-clients} become authorities, and {@code preferred_username} becomes the principal name.
 * <p>
 * The filter chain needs a {@code ReactiveJwtDecoder}: the one built here from
 * {@code spring.security.oauth2.resourceserver.jwt.issuer-uri}, or the application's own. Without one, Spring Boot's
 * default security stays in place. Runs before Spring Boot's reactive security auto-configuration, so Boot's
 * defaults back off. Each bean backs off if
 * the application defines its own {@code SecurityWebFilterChain}, {@code ReactiveJwtDecoder} or
 * {@code ReactiveJwtAuthenticationConverter}.
 */
@AutoConfiguration(beforeName = {
		"org.springframework.boot.security.autoconfigure.web.reactive.ReactiveWebSecurityAutoConfiguration",
		"org.springframework.boot.security.autoconfigure.actuate.web.reactive.ReactiveManagementWebSecurityAutoConfiguration",
		"org.springframework.boot.security.autoconfigure.ReactiveUserDetailsServiceAutoConfiguration",
		"org.springframework.boot.security.oauth2.server.resource.autoconfigure.reactive.ReactiveOAuth2ResourceServerAutoConfiguration",
		"org.springframework.boot.security.oauth2.server.resource.autoconfigure.web.reactive.ReactiveOAuth2ResourceServerWebSecurityAutoConfiguration" })
@ConditionalOnWebApplication(type = Type.REACTIVE)
@EnableConfigurationProperties(OAuth2ResourceServerProperties.class)
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
public class SecurityConfig {

	private final Optional<SecurityConfigProperty> securityConfigProperty;

	public SecurityConfig(ObjectProvider<SecurityConfigProperty> securityConfigProperty) {
		this.securityConfigProperty = Optional.ofNullable(securityConfigProperty.getIfAvailable());
	}

	/** Decoder for {@code spring.security.oauth2.resourceserver.jwt.issuer-uri}; reads the issuer's metadata at startup. */
	@Bean
	@ConditionalOnMissingBean
	@ConditionalOnProperty("spring.security.oauth2.resourceserver.jwt.issuer-uri")
	public ReactiveJwtDecoder jwtDecoderByIssuerUriPrimary(OAuth2ResourceServerProperties properties) {
		NimbusReactiveJwtDecoder jwtDecoder = (NimbusReactiveJwtDecoder) ReactiveJwtDecoders
				.fromIssuerLocation(properties.getJwt().getIssuerUri());
		// Use preferred_username from claims as authentication name, instead of UUID subject
		jwtDecoder.setClaimSetConverter(new UsernameSubClaimAdapter());
		return jwtDecoder;
	}

	@Bean
	@ConditionalOnMissingBean
	@ConditionalOnBean(ReactiveJwtDecoder.class)
	SecurityWebFilterChain springWebFilterChain(ServerHttpSecurity http,
			ReactiveJwtAuthenticationConverter jwtAuthenticationConverter) {
		// Validate tokens through configured OpenID Provider
		http.oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)));

		Optional<String[]> ignorePaths = securityConfigProperty.map(SecurityConfigProperty::getIgnorePaths)
				.filter(Predicate.not(Set::isEmpty))
				.map(paths -> paths.stream().toArray(String[]::new));

		http.authorizeExchange((AuthorizeExchangeSpec spec) -> {
			ignorePaths.ifPresent(paths -> spec.pathMatchers(paths).permitAll());
			spec.anyExchange().authenticated();
		});

		http.csrf(ServerHttpSecurity.CsrfSpec::disable);
		return http.build();
	}

	@Bean
	@ConditionalOnMissingBean
	ReactiveJwtAuthenticationConverter reactiveJwtAuthenticationConverter() {
		ReactiveJwtAuthenticationConverter converter = new ReactiveJwtAuthenticationConverter();
		Collection<String> clients = securityConfigProperty.map(SecurityConfigProperty::getResourceServerClients)
				.orElse(Collections.emptySet());
		// Convert realm_access.roles claims to granted authorities, for use in access decisions
		converter.setJwtGrantedAuthoritiesConverter(new KeycloakReactiveRealmRoleConverter(clients));
		return converter;
	}

}
