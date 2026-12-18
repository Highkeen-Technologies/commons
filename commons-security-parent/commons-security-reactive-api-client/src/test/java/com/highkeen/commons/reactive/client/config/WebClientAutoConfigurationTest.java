package com.highkeen.commons.reactive.client.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.jackson2.autoconfigure.Jackson2AutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.web.reactive.function.client.WebClient;

import com.highkeen.commons.security.config.autoconfigure.SecurityConfigPropertyAutoConfiguration;

@SuppressWarnings("removal")
class WebClientAutoConfigurationTest {

	private final ApplicationContextRunner runner = new ApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(Jackson2AutoConfiguration.class,
					SecurityConfigPropertyAutoConfiguration.class, WebClientConfiguration.class));

	@Test
	void isRegistered() {
		assertThat(ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader()).getCandidates())
				.contains(WebClientConfiguration.class.getName());
	}

	@Test
	void providesAWebClientAndAFreshBuilderPerInjection() {
		runner.run(context -> {
			assertThat(context).hasSingleBean(WebClient.class);
			assertThat(context.getBean(WebClient.Builder.class)).isNotSameAs(context.getBean(WebClient.Builder.class));
		});
	}

	@Test
	void ownWebClientReplacesTheLibraryOne() {
		WebClient own = WebClient.create();
		runner.withBean(WebClient.class, () -> own)
				.run(context -> assertThat(context).getBean(WebClient.class).isSameAs(own));
	}
}
