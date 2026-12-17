package com.highkeen.commons.dao.rdbms.reactive.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.ReactiveAuditorAware;
import org.springframework.data.r2dbc.config.EnableR2dbcAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;

import reactor.core.publisher.Mono;

/**
 * Enables R2DBC auditing. {@code rowCreatedBy} / {@code rowLastUpdatedBy} get the authenticated user's name from
 * the reactive security context (with {@code commons-reactive-security} that is the {@code preferred_username}
 * claim), or {@link #UNKNOWN_AUDITOR} when there is none, the same fallback {@code commons-dao-jpa} uses.
 * <p>
 * To supply the auditor yourself, declare your own {@code ReactiveAuditorAware} bean with {@code @Primary}.
 */
@Configuration
@EnableR2dbcAuditing
public class R2DBCConfig {

	public static final String UNKNOWN_AUDITOR = "NA";

	@Bean
	ReactiveAuditorAware<String> highkeenReactiveAuditorAware() {
		return R2DBCConfig::currentAuditor;
	}

	static Mono<String> currentAuditor() {
		return ReactiveSecurityContextHolder.getContext()
				.map(SecurityContext::getAuthentication)
				.filter(Authentication::isAuthenticated)
				.map(Authentication::getName)
				.defaultIfEmpty(UNKNOWN_AUDITOR);
	}
}
