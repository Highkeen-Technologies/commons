package com.highkeen.commons.dao.jpa.domain.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.highkeen.commons.dao.jpa.domain.AbstractBaseEntity;
import com.highkeen.commons.util.AuditUtil;

class AuditListenerTest {

	static class Plan extends AbstractBaseEntity<Long> {
		private static final long serialVersionUID = 1L;

		@Override
		public Long getKey() {
			return 1L;
		}
	}

	private final AuditListener listener = new AuditListener();

	@AfterEach
	void reset() {
		AuditUtil.clear();
		SecurityContextHolder.clearContext();
	}

	@Test
	void servletRequestRecordsTheLoggedInUser() {
		SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("asha", null, "MEMBER"));
		Plan plan = new Plan();
		listener.fireAtCreate(plan);
		assertThat(plan.getRowCreatedBy()).isEqualTo("asha");
		assertThat(plan.getRowLastUpdatedBy()).isEqualTo("asha");
		assertThat(plan.getRowLastModProcName()).isEqualTo("Manual");
	}

	@Test
	void updateKeepsCreatorAndRecordsUpdater() {
		Plan plan = new Plan();
		AuditUtil.setCurrentUserId("ravi");
		AuditUtil.setProcName("PLAN_IMPORT");
		listener.fireAtCreate(plan);

		AuditUtil.clear();
		SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("asha", null, "ADMIN"));
		listener.setLastUpdate(plan);

		assertThat(plan.getRowCreatedBy()).isEqualTo("ravi");
		assertThat(plan.getRowLastUpdatedBy()).isEqualTo("asha");
	}

	@Test
	void noUserRecordsNA() {
		Plan plan = new Plan();
		listener.fireAtCreate(plan);
		assertThat(plan.getRowCreatedBy()).isEqualTo("NA");
	}
}
