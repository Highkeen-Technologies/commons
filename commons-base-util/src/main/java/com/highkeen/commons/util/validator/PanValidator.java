package com.highkeen.commons.util.validator;

public class PanValidator extends StringValidator  {
	
	private static final String PATTERN="[A-Z]{5}[0-9]{4}[A-Z]{1}";

	@Override
	public Object validateAndConvert(Object data, String pattern) {
		return super.validateAndConvert(data, PATTERN);
	}

}
