package com.highkeen.commons.dao.domain.audit;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import reactor.core.publisher.Mono;

/** Spring Security lookups, kept apart so {@link HighkeenAuditor} loads without Spring Security. */
final class SecurityAuditor {

	private SecurityAuditor() {
	}

	static String currentUser() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		return isUser(authentication) ? authentication.getName() : null;
	}

	static Mono<String> currentReactiveUser() {
		return ReactiveSecurityContextHolder.getContext()
				.map(SecurityContext::getAuthentication)
				.filter(SecurityAuditor::isUser)
				.map(Authentication::getName);
	}

	private static boolean isUser(Authentication authentication) {
		return authentication != null && authentication.isAuthenticated()
				&& !(authentication instanceof AnonymousAuthenticationToken);
	}
}
