package com.highkeen.commons.dao.rdbms.reactive.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.ReactiveAuditorAware;
import org.springframework.data.r2dbc.config.EnableR2dbcAuditing;

import com.highkeen.commons.dao.domain.audit.HighkeenAuditor;

/**
 * Auto-configuration that enables R2DBC auditing. {@code rowCreatedBy} / {@code rowLastUpdatedBy} get the
 * authenticated user's name from the reactive security context (with {@code commons-reactive-security} that is the
 * {@code preferred_username} claim), or {@link #UNKNOWN_AUDITOR} when there is none; see
 * {@link HighkeenAuditor#reactiveAuditorAware()}.
 * <p>
 * To supply the auditor yourself, declare your own {@code ReactiveAuditorAware} bean. If the application already
 * enables auditing with {@code @EnableR2dbcAuditing}, this configuration backs off.
 */
@AutoConfiguration
public class R2DBCConfig {

	public static final String UNKNOWN_AUDITOR = HighkeenAuditor.UNKNOWN_AUDITOR;

	@Bean
	@ConditionalOnMissingBean(ReactiveAuditorAware.class)
	ReactiveAuditorAware<String> highkeenReactiveAuditorAware() {
		return HighkeenAuditor.reactiveAuditorAware();
	}

	@Configuration(proxyBeanMethods = false)
	@ConditionalOnMissingBean(name = "r2dbcAuditingHandler")
	@EnableR2dbcAuditing
	static class Auditing {
	}
}
