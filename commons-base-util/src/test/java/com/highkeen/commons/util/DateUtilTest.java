package com.highkeen.commons.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DateUtilTest {

	private static final long DAY = 24L * 60 * 60 * 1000;

	@Test
	void durationInDaysCountsWholeDaysInEitherOrder() {
		assertThat(DateUtil.durationInDays(1728419696761L, 1728592496761L)).isEqualTo(2);
		assertThat(DateUtil.durationInDays(1728592496761L, 1728419696761L)).isEqualTo(2);
		assertThat(DateUtil.durationInDays(0, 365 * DAY + DAY - 1)).isEqualTo(365);
	}

	@Test
	void userActivityIsStoredAsGiven() {
		AuditUtil.setProcName("proc");
		AuditUtil.setUserActivity("upload");
		assertThat(AuditUtil.getUserActivity()).isEqualTo("upload");
	}
}
