package com.highkeen.commons.client.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import com.highkeen.commons.security.dto.AccessTokenResponse;

class ClientCredentialsTokenCacheTest {

	static class MutableClock extends Clock {
		Instant now = Instant.parse("2026-01-01T00:00:00Z");

		@Override
		public ZoneOffset getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(java.time.ZoneId zone) {
			return this;
		}

		@Override
		public Instant instant() {
			return now;
		}
	}

	@Test
	void reusesTokenUntilShortlyBeforeExpiry() {
		MutableClock clock = new MutableClock();
		ClientCredentialsTokenCache cache = new ClientCredentialsTokenCache(clock);
		AtomicInteger calls = new AtomicInteger();
		java.util.function.Function<String, AccessTokenResponse> fetcher = id -> {
			AccessTokenResponse r = new AccessTokenResponse();
			r.setToken("token-" + calls.incrementAndGet());
			r.setExpiresIn(300);
			return r;
		};

		assertThat(cache.get("svc", fetcher)).isEqualTo("token-1");
		clock.now = clock.now.plus(Duration.ofSeconds(260));
		assertThat(cache.get("svc", fetcher)).isEqualTo("token-1");
		clock.now = clock.now.plus(Duration.ofSeconds(15)); // 275s: within 30s of expiry
		assertThat(cache.get("svc", fetcher)).isEqualTo("token-2");
		assertThat(cache.get("other", fetcher)).isEqualTo("token-3");
		assertThat(calls).hasValue(3);
	}
}
