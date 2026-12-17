package com.highkeen.commons.dao.domain.audit;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolder;

import com.highkeen.commons.util.AuditUtil;

import reactor.test.StepVerifier;

class HighkeenAuditorTest {

	@AfterEach
	void reset() {
		AuditUtil.clear();
		SecurityContextHolder.clearContext();
	}

	@Test
	void noUserGivesNA() {
		assertThat(HighkeenAuditor.current()).isEqualTo("NA");
		assertThat(HighkeenAuditor.auditorAware().getCurrentAuditor()).contains("NA");
	}

	@Test
	void loggedInUserIsUsedOutsideAxon() {
		SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("asha", null, "MEMBER"));
		assertThat(HighkeenAuditor.current()).isEqualTo("asha");
	}

	@Test
	void auditUtilWinsOverTheLoggedInUser() {
		// inside an Axon event handler: record who sent the command, not the current caller
		SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("asha", null, "MEMBER"));
		AuditUtil.setCurrentUserId("ravi");
		assertThat(HighkeenAuditor.current()).isEqualTo("ravi");
	}

	@Test
	void anonymousAndBlankAreIgnored() {
		SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken("key", "anonymousUser",
				List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS"))));
		AuditUtil.setCurrentUserId(" ");
		assertThat(HighkeenAuditor.current()).isEqualTo("NA");
	}

	@Test
	void reactiveAuditorUsesTheReactorContext() {
		var auth = new TestingAuthenticationToken("asha", null, "MEMBER");
		StepVerifier.create(HighkeenAuditor.reactiveAuditorAware().getCurrentAuditor()
				.contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth))).expectNext("asha")
				.verifyComplete();
		StepVerifier.create(HighkeenAuditor.reactiveAuditorAware().getCurrentAuditor()).expectNext("NA")
				.verifyComplete();
	}
}
