package com.highkeen.commons.util.validator;

/**
 * Validates a raw value (e.g. a cell of an uploaded file) and converts it to its Java type.
 * <p>
 * Implementations return the converted value, or throw
 * {@link com.highkeen.commons.util.business.exception.HighkeenException} with code {@code ERR-10} when the value
 * is invalid. They never return a sentinel such as {@code false} or the unconverted input.
 */
public interface DataTypeValidator {

	/**
	 * @param data    the raw value; {@code null} is always invalid
	 * @param pattern validator-specific format (regex, date pattern or locale), or {@code null} for the default
	 * @return the converted value
	 */
	Object validateAndConvert(Object data, String pattern);
}
