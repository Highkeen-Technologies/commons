package com.highkeen.commons.util.validator;

import com.highkeen.commons.exception.message.ExceptionMessage;
import com.highkeen.commons.util.business.exception.HighkeenException;

/** Builds the single exception type every validator throws: {@link HighkeenException} with code {@code ERR-10}. */
final class ValidationFailures {

	private ValidationFailures() {
	}

	static HighkeenException invalid(String message) {
		return new HighkeenException(ExceptionMessage.VALIDATION_FAILED.getErrorCd(), message);
	}

	static HighkeenException invalid(String message, Throwable cause) {
		return new HighkeenException(ExceptionMessage.VALIDATION_FAILED.getErrorCd(), message, cause);
	}
}
