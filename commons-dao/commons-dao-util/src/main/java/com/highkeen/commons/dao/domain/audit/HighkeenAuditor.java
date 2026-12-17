package com.highkeen.commons.dao.domain.audit;

import java.util.Optional;

import org.springframework.data.domain.AuditorAware;
import org.springframework.data.domain.ReactiveAuditorAware;
import org.springframework.util.ClassUtils;

import com.highkeen.commons.util.AuditUtil;

import reactor.core.publisher.Mono;

/**
 * Who to record in the audit columns ({@code rowCreatedBy} / {@code rowLastUpdatedBy}), the same way for every
 * store.
 * <p>
 * Blocking code ({@link #current()}, JPA, blocking MongoDB) uses, in order:
 * <ol>
 * <li>{@link AuditUtil#getCurrentUserId()} when set: an Axon event handler (the user who sent the original command,
 * set by {@code commons-security-util}) or a batch job that sets it explicitly;</li>
 * <li>the authenticated user in Spring Security's {@code SecurityContextHolder} (a servlet request; with
 * {@code commons-security} that is the {@code preferred_username} claim), anonymous users excluded;</li>
 * <li>{@link #UNKNOWN_AUDITOR}.</li>
 * </ol>
 * Reactive code ({@link #reactiveAuditorAware()}) uses the authenticated user in the Reactor context, then
 * {@link #UNKNOWN_AUDITOR}; thread-locals such as {@code AuditUtil} don't follow a reactive pipeline.
 * <p>
 * Spring Security and Reactor are optional: without them the matching step is skipped.
 */
public final class HighkeenAuditor {

	/** Recorded when no user is known, e.g. a scheduled job. */
	public static final String UNKNOWN_AUDITOR = "NA";

	private static final boolean SECURITY_PRESENT = ClassUtils.isPresent(
			"org.springframework.security.core.context.SecurityContextHolder", HighkeenAuditor.class.getClassLoader());

	private HighkeenAuditor() {
	}

	/** @return the current auditor for blocking code; never {@code null} */
	public static String current() {
		String explicit = AuditUtil.getCurrentUserId();
		if (explicit != null && !explicit.isBlank()) {
			return explicit;
		}
		if (SECURITY_PRESENT) {
			String user = SecurityAuditor.currentUser();
			if (user != null) {
				return user;
			}
		}
		return UNKNOWN_AUDITOR;
	}

	/**
	 * For blocking Spring Data auditing (e.g. MongoDB):
	 * {@code @EnableMongoAuditing(auditorAwareRef = "highkeenAuditorAware")} with
	 * {@code @Bean AuditorAware<String> highkeenAuditorAware() { return HighkeenAuditor.auditorAware(); }}.
	 *
	 * @return an {@code AuditorAware} backed by {@link #current()}
	 */
	public static AuditorAware<String> auditorAware() {
		return () -> Optional.of(current());
	}

	/**
	 * For reactive Spring Data auditing (R2DBC, reactive MongoDB, Elasticsearch).
	 *
	 * @return a {@code ReactiveAuditorAware} that emits the authenticated user's name from the Reactor context, or
	 *         {@link #UNKNOWN_AUDITOR}
	 */
	public static ReactiveAuditorAware<String> reactiveAuditorAware() {
		if (!SECURITY_PRESENT) {
			return () -> Mono.just(UNKNOWN_AUDITOR);
		}
		return () -> SecurityAuditor.currentReactiveUser().defaultIfEmpty(UNKNOWN_AUDITOR);
	}
}
