package com.highkeen.commons.security;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.security.oauth2.server.resource.autoconfigure.OAuth2ResourceServerProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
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


@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true, jsr250Enabled = true)
public class WebSecurityConfiguration {

	@Autowired(required = false)
	private SecurityConfigProperty securityConfigProperty;

	@Value("${spring.security.debug:false}")
	boolean securityDebug;


    @Bean
    @ConditionalOnMissingBean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		// Validate tokens through configured OpenID Provider
		http.oauth2ResourceServer(oauth2 -> oauth2
				.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
		// Require authentication for all requests
		http.authorizeHttpRequests(auth -> auth.anyRequest().authenticated());
		// Allow showing pages within a frame
		// http.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
		http.headers(headers -> headers
				// do not use any default headers unless explicitly listed
				.defaultsDisabled()
				.cacheControl(Customizer.withDefaults()));

		return http.build();
	}

    @ConditionalOnMissingBean
    @Bean
    WebSecurityCustomizer webSecurityCustomizer() {
		return (web) -> {
			Optional.ofNullable(securityConfigProperty).map(SecurityConfigProperty::getIgnorePaths)
			.map(paths -> paths.stream().toArray(String[]::new)).ifPresent(web.debug(securityDebug).ignoring()::requestMatchers);
		};
	}


    @Bean
    @Primary
    JwtDecoder jwtDecoderByIssuerUri(OAuth2ResourceServerProperties properties) {
		String issuerUri = properties.getJwt().getIssuerUri();
		NimbusJwtDecoder jwtDecoder = (NimbusJwtDecoder) JwtDecoders.fromIssuerLocation(issuerUri);
		// Use preferred_username from claims as authentication name, instead of UUID
		// subject
		jwtDecoder.setClaimSetConverter(new UsernameSubClaimAdapter());
		return jwtDecoder;
	}

    @Bean
    @Primary
    JwtAuthenticationConverter jwtAuthenticationConverter() {
		JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
		Collection<String> c = Optional.ofNullable(securityConfigProperty)
				.map(SecurityConfigProperty::getResourceServerClients).orElse(Collections.emptySet());
		// Convert realm_access.roles claims to granted authorities, for use in access
		// decisions
		jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(new KeycloakRealmRoleConverter(c));
		return jwtAuthenticationConverter;
	}

}