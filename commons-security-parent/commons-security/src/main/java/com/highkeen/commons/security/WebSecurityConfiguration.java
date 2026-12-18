package com.highkeen.commons.security;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication.Type;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.security.oauth2.server.resource.autoconfigure.OAuth2ResourceServerProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtDecoders;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import com.highkeen.commons.security.config.SecurityConfigProperty;

/**
 * Auto-configuration that protects a servlet application with Keycloak JWTs: every request needs a valid token,
 * except {@code com.highkeen.commons.security.config.ignore-paths}. Realm roles and the roles of
 * {@code resource-server-clients} become authorities, and {@code preferred_username} becomes the principal name.
 * <p>
 * The filter chain needs a {@code JwtDecoder}: the one built here from
 * {@code spring.security.oauth2.resourceserver.jwt.issuer-uri}, or the application's own. Without one, Spring Boot's
 * default security stays in place. Runs before Spring Boot's security auto-configuration, so Boot's default filter
 * chain and decoder back off. Each bean backs off if the application defines its own {@code SecurityFilterChain}, {@code JwtDecoder},
 * {@code JwtAuthenticationConverter} or {@code WebSecurityCustomizer}.
 */
@AutoConfiguration(beforeName = {
		"org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration",
		"org.springframework.boot.security.autoconfigure.actuate.web.servlet.ManagementWebSecurityAutoConfiguration",
		"org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration",
		"org.springframework.boot.security.oauth2.server.resource.autoconfigure.OAuth2ResourceServerAutoConfiguration",
		"org.springframework.boot.security.oauth2.server.resource.autoconfigure.web.OAuth2ResourceServerWebSecurityAutoConfiguration" })
@ConditionalOnWebApplication(type = Type.SERVLET)
@EnableConfigurationProperties(OAuth2ResourceServerProperties.class)
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true, jsr250Enabled = true)
public class WebSecurityConfiguration {

	private final Optional<SecurityConfigProperty> securityConfigProperty;

	@Value("${spring.security.debug:false}")
	boolean securityDebug;

	public WebSecurityConfiguration(ObjectProvider<SecurityConfigProperty> securityConfigProperty) {
		this.securityConfigProperty = Optional.ofNullable(securityConfigProperty.getIfAvailable());
	}

	/** Decoder for {@code spring.security.oauth2.resourceserver.jwt.issuer-uri}; reads the issuer's metadata at startup. */
	@Bean
	@ConditionalOnMissingBean
	@ConditionalOnProperty("spring.security.oauth2.resourceserver.jwt.issuer-uri")
	JwtDecoder jwtDecoderByIssuerUri(OAuth2ResourceServerProperties properties) {
		NimbusJwtDecoder jwtDecoder = (NimbusJwtDecoder) JwtDecoders
				.fromIssuerLocation(properties.getJwt().getIssuerUri());
		// Use preferred_username from claims as authentication name, instead of UUID subject
		jwtDecoder.setClaimSetConverter(new UsernameSubClaimAdapter());
		return jwtDecoder;
	}

	@Bean
	@ConditionalOnMissingBean
	@ConditionalOnBean(JwtDecoder.class)
	SecurityFilterChain filterChain(HttpSecurity http, JwtAuthenticationConverter jwtAuthenticationConverter)
			throws Exception {
		// Validate tokens through configured OpenID Provider
		http.oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)));
		// Require authentication for all requests
		http.authorizeHttpRequests(auth -> auth.anyRequest().authenticated());
		http.headers(headers -> headers
				// do not use any default headers unless explicitly listed
				.defaultsDisabled()
				.cacheControl(Customizer.withDefaults()));
		return http.build();
	}

	@Bean
	@ConditionalOnMissingBean
	WebSecurityCustomizer webSecurityCustomizer() {
		return web -> securityConfigProperty.map(SecurityConfigProperty::getIgnorePaths)
				.map(paths -> paths.stream().toArray(String[]::new))
				.ifPresent(web.debug(securityDebug).ignoring()::requestMatchers);
	}

	@Bean
	@ConditionalOnMissingBean
	JwtAuthenticationConverter jwtAuthenticationConverter() {
		JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
		Collection<String> clients = securityConfigProperty.map(SecurityConfigProperty::getResourceServerClients)
				.orElse(Collections.emptySet());
		// Convert realm_access.roles claims to granted authorities, for use in access decisions
		jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(new KeycloakRealmRoleConverter(clients));
		return jwtAuthenticationConverter;
	}
}
