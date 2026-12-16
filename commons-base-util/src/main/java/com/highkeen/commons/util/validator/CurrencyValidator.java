package com.highkeen.commons.util.validator;

import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Locale;
import java.util.Optional;

import com.highkeen.commons.exception.message.ExceptionMessage;
import com.highkeen.commons.util.business.exception.HighkeenException;

public class CurrencyValidator implements DataTypeValidator {

	
	private static final String language = "en";
	private static final String country = "IN";
										
	@Override
	public Object validateAndConvert(Object data, String localeStr) {
		
		if (data instanceof String) {
			
			Locale conversionLocale = Optional.ofNullable(localeStr).map(locale -> new Locale(locale.split("_")[0],locale.split("_")[1])).orElseGet(() -> new Locale(language, country));
			
			try {
				NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(conversionLocale);
				return currencyFormat.parse(data.toString());
			} catch (ParseException e) {
				throw new HighkeenException(ExceptionMessage.VALIDATION_FAILED.getErrorCd(), "Invalid currency", e);
			}
		} else
			throw new HighkeenException(ExceptionMessage.VALIDATION_FAILED.getErrorCd(), "Invalid currency");
	}

}
