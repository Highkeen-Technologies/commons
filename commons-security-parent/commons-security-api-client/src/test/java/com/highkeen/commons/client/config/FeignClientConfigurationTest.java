package com.highkeen.commons.client.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.time.Instant;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2AccessToken.TokenType;

import com.highkeen.commons.security.config.autoconfigure.SecurityConfigPropertyAutoConfiguration;

import feign.RequestInterceptor;
import feign.RequestTemplate;

class FeignClientConfigurationTest {

	private final ApplicationContextRunner runner = new ApplicationContextRunner().withConfiguration(
			AutoConfigurations.of(SecurityConfigPropertyAutoConfiguration.class, FeignClientConfiguration.class));

	@AfterEach
	void clear() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void isRegistered() {
		assertThat(ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader()).getCandidates())
				.contains(FeignClientConfiguration.class.getName());
	}

	@Test
	void withoutOAuth2ClientTheUsersTokenIsRelayed() {
		runner.run(context -> {
			assertThat(context).hasSingleBean(RequestInterceptor.class).hasBean("bearerTokenRelayInterceptor");
			var token = new OAuth2AccessToken(TokenType.BEARER, "user-token", Instant.now(),
					Instant.now().plusSeconds(60));
			SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("asha", token));

			RequestTemplate template = new RequestTemplate();
			context.getBean(RequestInterceptor.class).apply(template);

			assertThat(template.headers().get("Authorization")).containsExactly("Bearer user-token");
		});
	}

	@Test
	void withOAuth2ClientServiceCallsUseClientCredentials() {
		runner.withBean(ClientRegistrationRepository.class, () -> mock(ClientRegistrationRepository.class))
				.withPropertyValues("com.highkeen.commons.security.config.default-client-registration-id=keycloak")
				.run(context -> assertThat(context).hasSingleBean(RequestInterceptor.class)
						.hasBean("clientCredentialsInterceptor"));
	}

	@Test
	void withOAuth2ClientTheRegistrationIdIsRequired() {
		runner.withBean(ClientRegistrationRepository.class, () -> mock(ClientRegistrationRepository.class))
				.run(context -> assertThat(context).hasFailed().getFailure()
						.hasStackTraceContaining("default-client-registration-id is not set"));
	}
}
