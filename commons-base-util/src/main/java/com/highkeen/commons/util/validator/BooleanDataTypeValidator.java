package com.highkeen.commons.util.validator;

import com.highkeen.commons.exception.message.ExceptionMessage;
import com.highkeen.commons.util.business.exception.HighkeenException;

public class BooleanDataTypeValidator implements DataTypeValidator {

	@Override
	public Object validateAndConvert(Object data, String pattern) {
		if (data instanceof Boolean) {
			return data;
		} else if (data instanceof String) {
			return Boolean.valueOf(data.toString());
		}
		throw new HighkeenException(ExceptionMessage.VALIDATION_FAILED.getErrorCd(), "Invalid boolean data");
	}

}
