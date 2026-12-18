package com.highkeen.commons.util.reactive.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.http.codec.autoconfigure.CodecsAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.ReactiveWebApplicationContextRunner;
import org.springframework.boot.webflux.autoconfigure.WebFluxAutoConfiguration;
import org.springframework.boot.webflux.autoconfigure.error.ErrorWebFluxAutoConfiguration;
import org.springframework.boot.webflux.error.ErrorWebExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.highkeen.commons.util.business.exception.HighkeenDataNotFoundException;
import com.highkeen.commons.util.reactive.rest.exception.handler.HighkeenReactiveExceptionHandler;

import reactor.core.publisher.Mono;

class HighkeenWebFluxErrorAutoConfigurationTest {

	@Configuration(proxyBeanMethods = false)
	static class Routes {
		@Bean
		RouterFunction<ServerResponse> routes() {
			return RouterFunctions.route()
					.GET("/members/1", request -> Mono.error(new HighkeenDataNotFoundException("ERR-01", "Member not found")))
					.GET("/boom", request -> Mono.error(new IllegalStateException("secret detail")))
					.build();
		}
	}

	private final ReactiveWebApplicationContextRunner runner = new ReactiveWebApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(CodecsAutoConfiguration.class, WebFluxAutoConfiguration.class,
					ErrorWebFluxAutoConfiguration.class, HighkeenWebFluxErrorAutoConfiguration.class))
			.withUserConfiguration(Routes.class);

	@Test
	void isRegistered() {
		assertThat(ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader()).getCandidates())
				.contains(HighkeenWebFluxErrorAutoConfiguration.class.getName());
	}

	@Test
	void replacesBootsErrorHandler() {
		runner.run(context -> assertThat(context).getBeans(ErrorWebExceptionHandler.class).hasSize(1)
				.allSatisfy((name, handler) -> assertThat(handler).isInstanceOf(HighkeenReactiveExceptionHandler.class)));
	}

	@Test
	void rendersHighkeenErrorsAsJson() {
		runner.run(context -> {
			WebTestClient client = WebTestClient.bindToApplicationContext(context).build();

			client.get().uri("/members/1").exchange()
					.expectStatus().isEqualTo(HttpStatus.NOT_FOUND)
					.expectBody()
					.jsonPath("$.code").isEqualTo("ERR-01")
					.jsonPath("$.message").isEqualTo("Member not found")
					.jsonPath("$.timestamp").isNumber();

			client.get().uri("/boom").exchange()
					.expectStatus().isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR)
					.expectBody().jsonPath("$.message").value(message -> assertThat(message).isNotEqualTo("secret detail"));
		});
	}

	@Test
	void notActiveOutsideReactiveWebApps() {
		new ApplicationContextRunner()
				.withConfiguration(AutoConfigurations.of(HighkeenWebFluxErrorAutoConfiguration.class))
				.run(context -> assertThat(context).doesNotHaveBean(HighkeenReactiveExceptionHandler.class));
	}
}
