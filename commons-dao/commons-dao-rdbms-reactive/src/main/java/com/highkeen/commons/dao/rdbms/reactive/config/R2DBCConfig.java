package com.highkeen.commons.dao.rdbms.reactive.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.ReactiveAuditorAware;
import org.springframework.data.r2dbc.config.EnableR2dbcAuditing;

import com.highkeen.commons.dao.domain.audit.HighkeenAuditor;

/**
 * Enables R2DBC auditing. {@code rowCreatedBy} / {@code rowLastUpdatedBy} get the authenticated user's name from
 * the reactive security context (with {@code commons-reactive-security} that is the {@code preferred_username}
 * claim), or {@link #UNKNOWN_AUDITOR} when there is none; see {@link HighkeenAuditor#reactiveAuditorAware()}.
 * <p>
 * To supply the auditor yourself, declare your own {@code ReactiveAuditorAware} bean with {@code @Primary}.
 */
@Configuration
@EnableR2dbcAuditing
public class R2DBCConfig {

	public static final String UNKNOWN_AUDITOR = HighkeenAuditor.UNKNOWN_AUDITOR;

	@Bean
	ReactiveAuditorAware<String> highkeenReactiveAuditorAware() {
		return HighkeenAuditor.reactiveAuditorAware();
	}
}
