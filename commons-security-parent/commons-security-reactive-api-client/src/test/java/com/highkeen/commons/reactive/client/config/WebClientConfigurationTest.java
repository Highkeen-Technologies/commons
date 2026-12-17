package com.highkeen.commons.reactive.client.config;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import com.highkeen.commons.security.dto.AccessTokenResponse;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class WebClientConfigurationTest {

	@Test
	void serviceTokenIsFetchedOnceAndReused() {
		AtomicInteger calls = new AtomicInteger();
		Mono<AccessTokenResponse> token = WebClientConfiguration.cachedUntilExpiry(Mono.fromSupplier(() -> {
			AccessTokenResponse r = new AccessTokenResponse();
			r.setToken("t" + calls.incrementAndGet());
			r.setExpiresIn(300);
			return r;
		}));

		StepVerifier.create(token.map(AccessTokenResponse::getToken)).expectNext("t1").verifyComplete();
		StepVerifier.create(token.map(AccessTokenResponse::getToken)).expectNext("t1").verifyComplete();
		org.assertj.core.api.Assertions.assertThat(calls).hasValue(1);
	}

	@Test
	void failuresAreNotCached() {
		AtomicInteger calls = new AtomicInteger();
		Mono<AccessTokenResponse> token = WebClientConfiguration.cachedUntilExpiry(Mono.defer(() -> {
			if (calls.incrementAndGet() == 1) {
				return Mono.error(new IllegalStateException("keycloak down"));
			}
			AccessTokenResponse r = new AccessTokenResponse();
			r.setToken("ok");
			r.setExpiresIn(300);
			return Mono.just(r);
		}));

		StepVerifier.create(token).expectError(IllegalStateException.class).verify(Duration.ofSeconds(5));
		StepVerifier.create(token.map(AccessTokenResponse::getToken)).expectNext("ok").verifyComplete();
	}
}
