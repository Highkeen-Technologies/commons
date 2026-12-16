package com.highkeen.commons.util.validator;

import org.springframework.util.NumberUtils;

import com.highkeen.commons.exception.message.ExceptionMessage;
import com.highkeen.commons.util.business.exception.HighkeenException;

public class DoubleDataTypeValidator implements DataTypeValidator {

	@Override
	public Object validateAndConvert(Object data, String pattern) {
		if (data instanceof Double) {
			return data;
		} else if (data instanceof String) {
			try {
				return NumberUtils.parseNumber(data.toString(), Double.class);
			} catch (NumberFormatException ex) {
				return false;
			}
		} else
			throw new HighkeenException(ExceptionMessage.VALIDATION_FAILED.getErrorCd(), "Invalid double data");
	}

}
