package com.highkeen.commons.util.validator;

import org.springframework.util.NumberUtils;

import com.highkeen.commons.exception.message.ExceptionMessage;
import com.highkeen.commons.util.business.exception.HighkeenDataNotFoundException;

public class LongDataTypeValidator implements DataTypeValidator {

	@Override
	public Object validateAndConvert(Object data, String pattern) {
		if (data instanceof Double) {
			return data;
		} else if (data instanceof String) {
			try {
				return NumberUtils.parseNumber(data.toString(), Long.class);
			} catch (NumberFormatException ex) {
				return false;
			}
		} else
			throw new HighkeenDataNotFoundException(ExceptionMessage.VALIDATION_FAILED.getErrorCd(), "Invalid long data");
	}

}
