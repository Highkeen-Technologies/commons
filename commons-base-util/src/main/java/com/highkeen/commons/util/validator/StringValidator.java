package com.highkeen.commons.util.validator;

import java.util.regex.Pattern;

/** Accepts any non-null value as a string; when a regex is given, the whole value must match it. */
public class StringValidator implements DataTypeValidator {

	@Override
	public Object validateAndConvert(Object data, String pattern) {
		if (data == null) {
			throw ValidationFailures.invalid("Invalid string data");
		}
		String value = data.toString();
		if (pattern != null && !Pattern.matches(pattern, value)) {
			throw ValidationFailures.invalid("Value does not match the expected format");
		}
		return value;
	}
}
