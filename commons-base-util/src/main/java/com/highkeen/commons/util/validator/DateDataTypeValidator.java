package com.highkeen.commons.util.validator;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Optional;

import com.highkeen.commons.exception.message.ExceptionMessage;
import com.highkeen.commons.util.business.exception.HighkeenException;

public class DateDataTypeValidator implements DataTypeValidator {

	private static final String DEFAULT_PATTERN = "dd-mm-yyyy";

	@Override
	public Object validateAndConvert(Object data, String pattern) {
		if (data instanceof Date) {
			return data;
		} else if (data instanceof String) {
			SimpleDateFormat simpleDateFormat = Optional.ofNullable(pattern).map(SimpleDateFormat::new)
					.orElse(new SimpleDateFormat(DEFAULT_PATTERN));
			try {
				return simpleDateFormat.parse(data.toString());
			} catch (ParseException e) {
				throw new HighkeenException(ExceptionMessage.VALIDATION_FAILED.getErrorCd(), "Invalid date", e);
			}
		} else
			throw new HighkeenException(ExceptionMessage.VALIDATION_FAILED.getErrorCd(), "Invalid date");
	}

}
