package com.highkeen.commons.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import com.highkeen.commons.security.config.autoconfigure.SecurityConfigPropertyAutoConfiguration;

import jakarta.servlet.Filter;

/** Sends requests through the auto-configured filter chain, with a stub decoder in place of Keycloak. */
class WebSecurityConfigurationTest {

	@RestController
	static class Endpoints {
		@GetMapping("/me")
		String me(Authentication authentication) {
			return authentication.getName() + " " + authentication.getAuthorities().stream()
					.map(GrantedAuthority::getAuthority).sorted().collect(Collectors.joining(","));
		}

		@GetMapping("/admin")
		@PreAuthorize("hasAuthority('MEMBER_ADMIN')")
		String admin() {
			return "admin";
		}

		@GetMapping("/public/ping")
		String ping() {
			return "pong";
		}
	}

	@Configuration(proxyBeanMethods = false)
	@EnableWebMvc
	static class App {
		@Bean
		Endpoints endpoints() {
			return new Endpoints();
		}
	}

	static JwtDecoder stubDecoder() {
		return token -> switch (token) {
		case "asha-token" -> jwt("asha", List.of("MEMBER"), List.of());
		case "admin-token" -> jwt("ravi", List.of("MEMBER"), List.of("MEMBER_ADMIN"));
		default -> throw new BadJwtException("bad token");
		};
	}

	static Jwt jwt(String user, List<String> realmRoles, List<String> clientRoles) {
		return Jwt.withTokenValue(user).header("alg", "none").subject(user).issuedAt(Instant.now())
				.expiresAt(Instant.now().plusSeconds(300))
				.claim("realm_access", Map.of("roles", realmRoles))
				.claim("resource_access", Map.of("member-service", Map.of("roles", clientRoles),
						"other-service", Map.of("roles", List.of("IGNORED"))))
				.build();
	}

	private final WebApplicationContextRunner runner = new WebApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(SecurityConfigPropertyAutoConfiguration.class,
					WebSecurityConfiguration.class, ServletWebSecurityAutoConfiguration.class))
			.withUserConfiguration(App.class)
			.withPropertyValues("com.highkeen.commons.security.config.ignore-paths=/public/**",
					"com.highkeen.commons.security.config.resource-server-clients=member-service");

	@Test
	void isRegistered() {
		assertThat(ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader()).getCandidates())
				.contains(WebSecurityConfiguration.class.getName(),
						SecurityConfigPropertyAutoConfiguration.class.getName());
	}

	@Test
	void requestsNeedAValidKeycloakToken() {
		runner.withBean(JwtDecoder.class, WebSecurityConfigurationTest::stubDecoder).run(context -> {
			MockMvc mvc = MockMvcBuilders.webAppContextSetup(context)
					.addFilters(context.getBean("springSecurityFilterChain", Filter.class)).build();

			mvc.perform(get("/me")).andExpect(status().isUnauthorized());
			mvc.perform(get("/me").header("Authorization", "Bearer forged")).andExpect(status().isUnauthorized());
			mvc.perform(get("/me").header("Authorization", "Bearer asha-token"))
					.andExpect(status().isOk())
					// FACTOR_BEARER is added by Spring Security 7 for bearer-token logins; IGNORED (other-service) is not
					.andExpect(content().string("asha FACTOR_BEARER,MEMBER"));
			mvc.perform(get("/public/ping")).andExpect(status().isOk()).andExpect(content().string("pong"));
		});
	}

	@Test
	void clientRolesFromConfiguredClientsDriveMethodSecurity() {
		runner.withBean(JwtDecoder.class, WebSecurityConfigurationTest::stubDecoder).run(context -> {
			MockMvc mvc = MockMvcBuilders.webAppContextSetup(context)
					.addFilters(context.getBean("springSecurityFilterChain", Filter.class)).build();

			mvc.perform(get("/admin").header("Authorization", "Bearer asha-token")).andExpect(status().isForbidden());
			mvc.perform(get("/admin").header("Authorization", "Bearer admin-token")).andExpect(status().isOk());
			mvc.perform(get("/me").header("Authorization", "Bearer admin-token"))
					.andExpect(content().string("ravi FACTOR_BEARER,MEMBER,MEMBER_ADMIN"));
		});
	}

	@Test
	void withoutADecoderBootsDefaultSecurityStays() {
		runner.run(context -> assertThat(context).hasNotFailed().doesNotHaveBean("filterChain")
				.hasSingleBean(SecurityFilterChain.class));
	}

	@Test
	void ownFilterChainReplacesTheLibraryOne() {
		runner.withBean(JwtDecoder.class, WebSecurityConfigurationTest::stubDecoder)
				.withBean("ownChain", SecurityFilterChain.class, () -> mock(SecurityFilterChain.class))
				.run(context -> assertThat(context).doesNotHaveBean("filterChain"));
	}

	@Test
	void notActiveOutsideServletApps() {
		new ApplicationContextRunner().withConfiguration(AutoConfigurations.of(WebSecurityConfiguration.class))
				.run(context -> assertThat(context).doesNotHaveBean(SecurityFilterChain.class));
	}
}
