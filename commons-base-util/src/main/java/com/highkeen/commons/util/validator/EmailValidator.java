package com.highkeen.commons.util.validator;

public class EmailValidator extends StringValidator {

	
	private static final String EMAIL_PATTERN = "\\\\b[\\\\w.%-]+@[-.\\\\w]+\\\\.[A-Za-z]{2,4}\\\\b";
	
										
	@Override
	public Object validateAndConvert(Object data, String localeStr) {
		
		return super.validateAndConvert(data, EMAIL_PATTERN);
	}

}
