package com.highkeen.commons.exception.constant;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import com.highkeen.commons.util.business.exception.HighkeenDataNotFoundException;
import com.highkeen.commons.util.business.exception.HighkeenException;
import com.highkeen.commons.util.business.exception.HighkeenInternalErrorException;
import com.highkeen.commons.util.business.exception.HighkeenInvalidOperationException;
import com.highkeen.commons.util.business.exception.HighkeenOperationLockedException;

class HttpStatusMapTest {

	static class MemberNotFoundException extends HighkeenDataNotFoundException {
		private static final long serialVersionUID = 1L;

		MemberNotFoundException() {
			super("ERR-01", "Member not found");
		}
	}

	@Test
	void mapsEveryExceptionType() {
		assertThat(HttpStatusMap.getStatus(HighkeenException.class)).isEqualTo(HttpStatus.BAD_REQUEST);
		assertThat(HttpStatusMap.getStatus(HighkeenInvalidOperationException.class)).isEqualTo(HttpStatus.BAD_REQUEST);
		assertThat(HttpStatusMap.getStatus(HighkeenDataNotFoundException.class)).isEqualTo(HttpStatus.NOT_FOUND);
		assertThat(HttpStatusMap.getStatus(HighkeenOperationLockedException.class)).isEqualTo(HttpStatus.LOCKED);
		assertThat(HttpStatusMap.getStatus(HighkeenInternalErrorException.class))
				.isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@Test
	void subclassesInheritTheirParentsStatus() {
		assertThat(HttpStatusMap.getStatus(MemberNotFoundException.class)).isEqualTo(HttpStatus.NOT_FOUND);
	}

	@Test
	void rebuildsExceptionsFromDownstreamStatuses() {
		assertThat(HttpStatusMap.getExceptionObject(HttpStatus.NOT_FOUND, "ERR-01", "gone"))
				.isInstanceOf(HighkeenDataNotFoundException.class).extracting(HighkeenException::getErrorCd)
				.isEqualTo("ERR-01");
		assertThat(HttpStatusMap.getExceptionObject(HttpStatus.INTERNAL_SERVER_ERROR, "ERR-08", "boom"))
				.isInstanceOf(HighkeenInternalErrorException.class);
		assertThat(HttpStatusMap.getExceptionObject(HttpStatus.CONFLICT, "ERR-09", "conflict"))
				.isExactlyInstanceOf(HighkeenException.class);
	}

	@Test
	void constructorWithCauseKeepsErrorCode() {
		Throwable cause = new IllegalStateException("root");
		for (HighkeenException e : new HighkeenException[] {
				new HighkeenException("ERR-X", "m", cause),
				new HighkeenDataNotFoundException("ERR-X", "m", cause),
				new HighkeenInvalidOperationException("ERR-X", "m", cause),
				new HighkeenOperationLockedException("ERR-X", "m", cause),
				new HighkeenInternalErrorException("ERR-X", "m", cause) }) {
			assertThat(e.getErrorCd()).as(e.getClass().getSimpleName()).isEqualTo("ERR-X");
			assertThat(e).hasMessage("m").hasCause(cause);
		}
	}
}
