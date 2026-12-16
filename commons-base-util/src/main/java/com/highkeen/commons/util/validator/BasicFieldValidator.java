package com.highkeen.commons.util.validator;

import com.highkeen.commons.util.vo.Field;

public abstract class BasicFieldValidator {

	public static Object valid(Field field, Object value) throws Exception {
		if (field.isRequired() || (!field.isRequired() && value != null)) {
			return field.getDataType().getDataTypeValidator().validateAndConvert(value, field.getFormat());
		} else {
			return value;
		}
	}
}
