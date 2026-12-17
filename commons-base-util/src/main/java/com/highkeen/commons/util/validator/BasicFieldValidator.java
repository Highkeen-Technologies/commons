package com.highkeen.commons.util.validator;

import com.highkeen.commons.util.vo.Field;

public abstract class BasicFieldValidator {

	/**
	 * Validates {@code value} against {@code field} and converts it to the field's type.
	 * <p>
	 * A {@code null} or blank string is treated as missing: it is rejected when the field is required and returned
	 * as {@code null} when it is optional.
	 *
	 * @param field the field definition
	 * @param value the raw value
	 * @return the converted value, or {@code null} for a missing optional value
	 * @throws com.highkeen.commons.util.business.exception.HighkeenException (code {@code ERR-10}) when the value is
	 *                                                                        missing but required, or invalid
	 */
	public static Object valid(Field field, Object value) {
		boolean missing = value == null || (value instanceof String s && s.isBlank());
		if (missing) {
			if (field.isRequired()) {
				throw ValidationFailures.invalid(field.getName() + " is required");
			}
			return null;
		}
		return field.getDataType().getDataTypeValidator().validateAndConvert(value, field.getFormat());
	}
}
