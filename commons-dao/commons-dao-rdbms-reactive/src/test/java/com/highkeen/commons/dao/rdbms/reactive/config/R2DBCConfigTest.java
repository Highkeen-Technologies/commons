package com.highkeen.commons.dao.rdbms.reactive.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;

import reactor.test.StepVerifier;

class R2DBCConfigTest {

	@Test
	void auditorIsTheAuthenticatedUser() {
		var auth = new TestingAuthenticationToken("asha", null, "MEMBER");
		StepVerifier.create(R2DBCConfig.currentAuditor()
				.contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth)))
				.expectNext("asha").verifyComplete();
	}

	@Test
	void auditorFallsBackWithoutAuthentication() {
		StepVerifier.create(R2DBCConfig.currentAuditor()).expectNext(R2DBCConfig.UNKNOWN_AUDITOR).verifyComplete();
	}
}
