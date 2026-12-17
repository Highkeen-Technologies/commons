package com.highkeen.commons.exception.constant;

import java.util.Map;

import org.springframework.http.HttpStatus;

import com.highkeen.commons.util.business.exception.HighkeenDataNotFoundException;
import com.highkeen.commons.util.business.exception.HighkeenException;
import com.highkeen.commons.util.business.exception.HighkeenInternalErrorException;
import com.highkeen.commons.util.business.exception.HighkeenInvalidOperationException;
import com.highkeen.commons.util.business.exception.HighkeenOperationLockedException;

/** Maps {@link HighkeenException} types to HTTP statuses and back. */
public abstract class HttpStatusMap {

	private static final Map<Class<? extends HighkeenException>, HttpStatus> HTTP_STATUS_MAP = Map.of(
			HighkeenException.class, HttpStatus.BAD_REQUEST,
			HighkeenInvalidOperationException.class, HttpStatus.BAD_REQUEST,
			HighkeenDataNotFoundException.class, HttpStatus.NOT_FOUND,
			HighkeenOperationLockedException.class, HttpStatus.LOCKED,
			HighkeenInternalErrorException.class, HttpStatus.INTERNAL_SERVER_ERROR);

	/** Exception rebuilt for an error status received from another service. */
	private static final Map<HttpStatus, Class<? extends HighkeenException>> HTTP_STATUS_TO_EXCEPTION_MAP = Map.of(
			HttpStatus.BAD_REQUEST, HighkeenException.class,
			HttpStatus.NOT_FOUND, HighkeenDataNotFoundException.class,
			HttpStatus.LOCKED, HighkeenOperationLockedException.class,
			HttpStatus.INTERNAL_SERVER_ERROR, HighkeenInternalErrorException.class);

	/**
	 * Status for an exception type. Subclasses inherit the status of their nearest mapped ancestor, so a custom
	 * {@code class MemberNotFound extends HighkeenDataNotFoundException} maps to 404.
	 *
	 * @param classz the exception type
	 * @return the mapped status; 400 when nothing in the hierarchy is mapped
	 */
	public static HttpStatus getStatus(Class<? extends HighkeenException> classz) {
		for (Class<?> c = classz; c != null && HighkeenException.class.isAssignableFrom(c); c = c.getSuperclass()) {
			HttpStatus status = HTTP_STATUS_MAP.get(c);
			if (status != null) {
				return status;
			}
		}
		return HttpStatus.BAD_REQUEST;
	}

	/**
	 * Rebuilds the exception matching an error status from another service.
	 *
	 * @param httpStatus the received status
	 * @param code       the received error code
	 * @param message    the received message
	 * @return the matching exception; {@link HighkeenException} (400) for statuses without a dedicated type
	 */
	public static HighkeenException getExceptionObject(HttpStatus httpStatus, String code, String message) {
		Class<? extends HighkeenException> clazz = HTTP_STATUS_TO_EXCEPTION_MAP.getOrDefault(httpStatus,
				HighkeenException.class);
		try {
			return clazz.getDeclaredConstructor(String.class, String.class).newInstance(code, message);
		} catch (ReflectiveOperationException e) {
			return new HighkeenInternalErrorException(code, message);
		}
	}
}
