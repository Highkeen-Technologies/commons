package com.highkeen.commons.util.validator;

/** Accepts {@link Boolean} values and the strings {@code true} / {@code false} (any case). */
public class BooleanDataTypeValidator implements DataTypeValidator {

	@Override
	public Object validateAndConvert(Object data, String pattern) {
		if (data instanceof Boolean) {
			return data;
		}
		if (data instanceof String text) {
			String value = text.trim();
			if (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false")) {
				return Boolean.valueOf(value);
			}
		}
		throw ValidationFailures.invalid("Invalid boolean data");
	}
}
