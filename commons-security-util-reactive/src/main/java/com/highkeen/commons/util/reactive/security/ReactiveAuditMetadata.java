package com.highkeen.commons.util.reactive.security;

import java.util.Map;

import com.highkeen.commons.reactive.security.UserMetaDataContextHolderReactive;
import com.highkeen.commons.security.audit.AuditMetadata;

import reactor.core.publisher.Mono;

/**
 * Builds {@link AuditMetadata} for the caller of a WebFlux request.
 * <p>
 * In WebFlux the user lives in the Reactor context, not on the thread, so it cannot be read by an Axon dispatch
 * interceptor. Attach it explicitly when sending a command:
 *
 * <pre>{@code
 * return ReactiveAuditMetadata.current()
 *         .flatMap(audit -> Mono.fromFuture(
 *                 commandGateway.send(command, Metadata.from(audit)).resultAs(String.class)));
 * }</pre>
 */
public final class ReactiveAuditMetadata {

	private ReactiveAuditMetadata() {
	}

	/** Audit metadata of the current user, or {@link AuditMetadata#anonymous()} when there is none. */
	public static Mono<Map<String, String>> current() {
		return Mono.defer(UserMetaDataContextHolderReactive::getUserMetaData)
				.map(AuditMetadata::of)
				.onErrorResume(e -> Mono.just(AuditMetadata.anonymous()))
				.defaultIfEmpty(AuditMetadata.anonymous());
	}
}
