package com.highkeen.commons.util.validator;


import java.util.regex.Pattern;

import com.highkeen.commons.exception.message.ExceptionMessage;
import com.highkeen.commons.util.business.exception.HighkeenDataNotFoundException;

public class StringValidator implements DataTypeValidator {

	@Override
	public Object validateAndConvert(Object data, String pattern) {
		
		if(pattern !=null && data!=null && Pattern.matches(pattern, data.toString())) {
			return data.toString();
		}
		else if (data != null)
			return data.toString();
		else
			throw new HighkeenDataNotFoundException(ExceptionMessage.VALIDATION_FAILED.getErrorCd(), "Invalid string data");
	}

}
