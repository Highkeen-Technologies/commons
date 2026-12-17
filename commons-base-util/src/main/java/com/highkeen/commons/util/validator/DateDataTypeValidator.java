package com.highkeen.commons.util.validator;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Converts to {@link Date} using a {@link SimpleDateFormat} pattern (default {@code dd-MM-yyyy}). Parsing is strict:
 * impossible dates such as {@code 31-02-2024} and trailing text are rejected.
 */
public class DateDataTypeValidator implements DataTypeValidator {

	private static final String DEFAULT_PATTERN = "dd-MM-yyyy";

	@Override
	public Object validateAndConvert(Object data, String pattern) {
		if (data instanceof Date) {
			return data;
		}
		if (!(data instanceof String text)) {
			throw ValidationFailures.invalid("Invalid date");
		}
		SimpleDateFormat format = new SimpleDateFormat(pattern != null ? pattern : DEFAULT_PATTERN);
		format.setLenient(false);
		String value = text.trim();
		ParsePosition position = new ParsePosition(0);
		Date date = format.parse(value, position);
		if (date == null || position.getIndex() != value.length()) {
			throw ValidationFailures.invalid("Invalid date");
		}
		return date;
	}
}
