package com.highkeen.commons.util.validator;

import java.math.BigDecimal;

/**
 * Converts to {@link Long}. Accepts integral numbers of any type (including {@code 5.0}, which spreadsheet parsers
 * produce for whole numbers) and strings such as {@code "42"}. Fractions and out-of-range values are rejected.
 */
public class LongDataTypeValidator implements DataTypeValidator {

	@Override
	public Object validateAndConvert(Object data, String pattern) {
		if (data instanceof Long || data instanceof Integer || data instanceof Short || data instanceof Byte) {
			return ((Number) data).longValue();
		}
		if (data instanceof Number || data instanceof String) {
			try {
				return new BigDecimal(data.toString().trim()).longValueExact();
			} catch (NumberFormatException | ArithmeticException e) {
				throw ValidationFailures.invalid("Invalid long data", e);
			}
		}
		throw ValidationFailures.invalid("Invalid long data");
	}
}
