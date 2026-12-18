package com.highkeen.commons.http.client.reactive.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;

import com.highkeen.commons.http.client.reactive.APIResponseAggregator;
import com.highkeen.commons.http.client.reactive.HttpClientReactiveUtil;

class HttpClientReactiveAutoConfigurationTest {

	private final ApplicationContextRunner runner = new ApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(HttpClientReactiveAutoConfiguration.class));

	@Test
	void isRegistered() {
		assertThat(ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader()).getCandidates())
				.contains(HttpClientReactiveAutoConfiguration.class.getName());
	}

	@Test
	void usesTheApplicationsWebClient() {
		WebClient own = WebClient.create();
		runner.withBean(WebClient.class, () -> own).run(context -> {
			assertThat(context).hasSingleBean(APIResponseAggregator.class);
			assertThat(ReflectionTestUtils.getField(context.getBean(HttpClientReactiveUtil.class), "webClient"))
					.isSameAs(own);
		});
	}

	@Test
	void worksWithoutAWebClientBean() {
		runner.run(context -> assertThat(
				ReflectionTestUtils.getField(context.getBean(HttpClientReactiveUtil.class), "webClient")).isNotNull());
	}
}
