package com.highkeen.commons.dao.rdbms.reactive.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.data.r2dbc.autoconfigure.DataR2dbcAutoConfiguration;
import org.springframework.boot.r2dbc.autoconfigure.R2dbcAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.ReactiveAuditorAware;
import org.springframework.data.r2dbc.config.EnableR2dbcAuditing;

import reactor.core.publisher.Mono;

class R2DBCConfigAutoConfigurationTest {

	private final ApplicationContextRunner runner = new ApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(R2dbcAutoConfiguration.class, DataR2dbcAutoConfiguration.class,
					R2DBCConfig.class))
			.withPropertyValues("spring.r2dbc.url=r2dbc:h2:mem:///r2dbc-autoconfig;DB_CLOSE_DELAY=-1");

	@Test
	void isRegistered() {
		assertThat(ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader()).getCandidates())
				.contains(R2DBCConfig.class.getName());
	}

	@Test
	void enablesAuditingWithTheHighkeenAuditor() {
		runner.run(context -> {
			assertThat(context).hasBean("r2dbcAuditingHandler").hasBean("highkeenReactiveAuditorAware");
			assertThat(context.getBean(ReactiveAuditorAware.class).getCurrentAuditor().block())
					.isEqualTo(R2DBCConfig.UNKNOWN_AUDITOR);
		});
	}

	@Test
	void ownAuditorReplacesTheLibraryOne() {
		ReactiveAuditorAware<String> own = () -> Mono.just("batch");
		runner.withBean("ownAuditor", ReactiveAuditorAware.class, () -> own).run(context -> {
			assertThat(context).doesNotHaveBean("highkeenReactiveAuditorAware");
			assertThat(context.getBean(ReactiveAuditorAware.class).getCurrentAuditor().block()).isEqualTo("batch");
		});
	}

	@Configuration(proxyBeanMethods = false)
	@EnableR2dbcAuditing
	static class OwnAuditing {
	}

	@Test
	void backsOffWhenTheAppEnablesAuditingItself() {
		runner.withUserConfiguration(OwnAuditing.class)
				.run(context -> assertThat(context).hasNotFailed().hasBean("r2dbcAuditingHandler"));
	}
}
