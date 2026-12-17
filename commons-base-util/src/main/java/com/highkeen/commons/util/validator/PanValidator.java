package com.highkeen.commons.util.validator;

/** Indian PAN, e.g. {@code ABCDE1234F}. The {@code pattern} argument is ignored. */
public class PanValidator extends StringValidator {

	private static final String PATTERN = "[A-Z]{5}[0-9]{4}[A-Z]";

	@Override
	public Object validateAndConvert(Object data, String pattern) {
		return super.validateAndConvert(data, PATTERN);
	}
}
