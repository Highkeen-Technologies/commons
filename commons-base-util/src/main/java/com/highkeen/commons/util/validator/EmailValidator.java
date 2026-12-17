package com.highkeen.commons.util.validator;

/** E-mail address such as {@code asha.rao@example.co.in}. The {@code pattern} argument is ignored. */
public class EmailValidator extends StringValidator {

	private static final String EMAIL_PATTERN = "[\\w.%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}";

	@Override
	public Object validateAndConvert(Object data, String pattern) {
		return super.validateAndConvert(data, EMAIL_PATTERN);
	}
}
