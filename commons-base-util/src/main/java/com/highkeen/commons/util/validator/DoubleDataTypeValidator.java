package com.highkeen.commons.util.validator;

/** Converts numbers and numeric strings to {@link Double}. NaN and infinity are rejected. */
public class DoubleDataTypeValidator implements DataTypeValidator {

	@Override
	public Object validateAndConvert(Object data, String pattern) {
		double value;
		if (data instanceof Number number) {
			value = number.doubleValue();
		} else if (data instanceof String text) {
			try {
				value = Double.parseDouble(text.trim());
			} catch (NumberFormatException e) {
				throw ValidationFailures.invalid("Invalid double data", e);
			}
		} else {
			throw ValidationFailures.invalid("Invalid double data");
		}
		if (!Double.isFinite(value)) {
			throw ValidationFailures.invalid("Invalid double data");
		}
		return value;
	}
}
