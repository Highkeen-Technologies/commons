package com.highkeen.commons.reactive.client.filter;

import com.highkeen.commons.security.HighkeenSecurityContext;
import com.highkeen.commons.security.HighkeenSecurityContext.IdentityType;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.context.Context;
import reactor.util.context.ContextView;

/**
 * Chooses which identity outgoing {@code WebClient} calls use, through the Reactor context rather than a
 * thread-local (Reactor may run a pipeline on any thread).
 *
 * <pre>{@code
 * // a scheduled job with no user: call other services with the client-credentials token
 * ReactiveIdentity.asSystem(memberClient.fetchAll()).subscribe();
 * }</pre>
 */
public final class ReactiveIdentity {

	private ReactiveIdentity() {
	}

	/** Runs {@code mono} (and every call it makes) with the service-account identity. */
	public static <T> Mono<T> asSystem(Mono<T> mono) {
		return mono.contextWrite(ReactiveIdentity::withSystem);
	}

	/** Runs {@code flux} (and every call it makes) with the service-account identity. */
	public static <T> Flux<T> asSystem(Flux<T> flux) {
		return flux.contextWrite(ReactiveIdentity::withSystem);
	}

	private static Context withSystem(Context context) {
		return context.put(IdentityType.class, IdentityType.SYSTEM);
	}

	/**
	 * Identity from the Reactor context; falls back to {@link HighkeenSecurityContext} for code that set it on the
	 * subscribing thread, then to {@link IdentityType#USER}.
	 */
	static IdentityType current(ContextView context) {
		IdentityType fallback = HighkeenSecurityContext.getCurrentIdentityType();
		return context.getOrDefault(IdentityType.class, fallback != null ? fallback : IdentityType.USER);
	}
}
