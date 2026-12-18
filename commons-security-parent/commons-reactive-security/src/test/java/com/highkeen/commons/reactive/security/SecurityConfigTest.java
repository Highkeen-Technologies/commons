package com.highkeen.commons.reactive.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.security.autoconfigure.web.reactive.ReactiveWebSecurityAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.ReactiveWebApplicationContextRunner;
import org.springframework.boot.webflux.autoconfigure.WebFluxAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.highkeen.commons.security.config.autoconfigure.SecurityConfigPropertyAutoConfiguration;

import reactor.core.publisher.Mono;

/** Sends requests through the auto-configured WebFlux filter chain, with a stub decoder in place of Keycloak. */
class SecurityConfigTest {

	@Configuration(proxyBeanMethods = false)
	static class Routes {
		@Bean
		RouterFunction<ServerResponse> routes() {
			return RouterFunctions.route()
					.GET("/me", request -> request.principal().flatMap(principal -> ServerResponse.ok()
							.bodyValue(principal.getName() + " " + ((org.springframework.security.core.Authentication) principal)
									.getAuthorities().stream().map(GrantedAuthority::getAuthority).sorted()
									.collect(Collectors.joining(",")))))
					.GET("/public/ping", request -> ServerResponse.ok().bodyValue("pong"))
					.build();
		}
	}

	static ReactiveJwtDecoder stubDecoder() {
		return token -> "asha-token".equals(token) ? Mono.just(jwt()) : Mono.error(new BadJwtException("bad token"));
	}

	static Jwt jwt() {
		return Jwt.withTokenValue("asha-token").header("alg", "none").subject("asha").issuedAt(Instant.now())
				.expiresAt(Instant.now().plusSeconds(300))
				.claim("realm_access", Map.of("roles", List.of("MEMBER")))
				.claim("resource_access", Map.of("member-service", Map.of("roles", List.of("MEMBER_ADMIN"))))
				.build();
	}

	private final ReactiveWebApplicationContextRunner runner = new ReactiveWebApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(WebFluxAutoConfiguration.class,
					SecurityConfigPropertyAutoConfiguration.class, SecurityConfig.class,
					ReactiveWebSecurityAutoConfiguration.class))
			.withUserConfiguration(Routes.class)
			.withPropertyValues("com.highkeen.commons.security.config.ignore-paths=/public/**",
					"com.highkeen.commons.security.config.resource-server-clients=member-service");

	@Test
	void isRegistered() {
		assertThat(ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader()).getCandidates())
				.contains(SecurityConfig.class.getName());
	}

	@Test
	void requestsNeedAValidKeycloakToken() {
		runner.withBean(ReactiveJwtDecoder.class, SecurityConfigTest::stubDecoder).run(context -> {
			WebTestClient client = WebTestClient.bindToApplicationContext(context).build();

			client.get().uri("/me").exchange().expectStatus().isUnauthorized();
			client.get().uri("/me").header("Authorization", "Bearer forged").exchange().expectStatus().isUnauthorized();
			client.get().uri("/me").header("Authorization", "Bearer asha-token").exchange()
					.expectStatus().isOk()
					.expectBody(String.class).value(body -> assertThat(body).startsWith("asha ")
							.contains("MEMBER", "MEMBER_ADMIN"));
			client.get().uri("/public/ping").exchange().expectStatus().isOk().expectBody(String.class).isEqualTo("pong");
		});
	}

	@Test
	void withoutADecoderBootsDefaultSecurityStays() {
		runner.run(context -> assertThat(context).hasNotFailed().doesNotHaveBean("springWebFilterChain"));
	}

	@Test
	void ownFilterChainReplacesTheLibraryOne() {
		runner.withBean(ReactiveJwtDecoder.class, SecurityConfigTest::stubDecoder)
				.withBean("ownChain", SecurityWebFilterChain.class, () -> mock(SecurityWebFilterChain.class))
				.run(context -> assertThat(context).doesNotHaveBean("springWebFilterChain"));
	}

	@Test
	void notActiveOutsideReactiveApps() {
		new ApplicationContextRunner().withConfiguration(AutoConfigurations.of(SecurityConfig.class))
				.run(context -> assertThat(context).doesNotHaveBean(SecurityWebFilterChain.class));
	}
}
