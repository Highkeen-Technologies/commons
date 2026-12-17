package com.highkeen.commons.client.config;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import com.highkeen.commons.security.dto.AccessTokenResponse;

/**
 * Caches client-credentials access tokens per client registration and reuses each one until shortly before it
 * expires, instead of requesting a new token for every outgoing call.
 */
public class ClientCredentialsTokenCache {

	/** A token is renewed this long before its {@code expires_in} runs out, to absorb clock skew and latency. */
	static final Duration RENEW_BEFORE_EXPIRY = Duration.ofSeconds(30);

	private record CachedToken(String value, Instant renewAt) {
	}

	private final Map<String, CachedToken> tokens = new ConcurrentHashMap<>();
	private final Clock clock;

	public ClientCredentialsTokenCache() {
		this(Clock.systemUTC());
	}

	ClientCredentialsTokenCache(Clock clock) {
		this.clock = clock;
	}

	/**
	 * @param registrationId the client registration the token belongs to
	 * @param fetcher        requests a new token for that registration
	 * @return a cached token that is still valid, or a newly fetched one
	 */
	public String get(String registrationId, Function<String, AccessTokenResponse> fetcher) {
		return tokens.compute(registrationId, (id, cached) -> {
			Instant now = clock.instant();
			if (cached != null && now.isBefore(cached.renewAt())) {
				return cached;
			}
			AccessTokenResponse response = fetcher.apply(id);
			return new CachedToken(response.getToken(),
					now.plusSeconds(response.getExpiresIn()).minus(RENEW_BEFORE_EXPIRY));
		}).value();
	}
}
