package com.highkeen.commons.util.validator;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParsePosition;
import java.util.Locale;

/**
 * Converts an amount to {@link BigDecimal}. Accepts numbers, plain numeric strings ({@code "1250.50"},
 * {@code "1,250.50"}) and strings with the locale's currency symbol ({@code "₹1,250.50"}). The {@code pattern}
 * argument is the locale as {@code lang_COUNTRY} (e.g. {@code en_US}); the default is {@code en_IN}.
 */
public class CurrencyValidator implements DataTypeValidator {

	private static final Locale DEFAULT_LOCALE = Locale.of("en", "IN");

	@Override
	public Object validateAndConvert(Object data, String localeStr) {
		if (data instanceof BigDecimal amount) {
			return amount;
		}
		if (data instanceof Number number) {
			return new BigDecimal(number.toString());
		}
		if (!(data instanceof String text) || text.isBlank()) {
			throw ValidationFailures.invalid("Invalid currency");
		}
		Locale locale = localeStr == null ? DEFAULT_LOCALE : Locale.forLanguageTag(localeStr.replace('_', '-'));
		String value = text.trim();
		BigDecimal amount = parse(NumberFormat.getCurrencyInstance(locale), value);
		if (amount == null) {
			amount = parse(NumberFormat.getNumberInstance(locale), value);
		}
		if (amount == null) {
			throw ValidationFailures.invalid("Invalid currency");
		}
		return amount;
	}

	/** Parses the whole value, or returns {@code null} if the format doesn't fit. */
	private static BigDecimal parse(NumberFormat format, String value) {
		if (format instanceof DecimalFormat decimalFormat) {
			decimalFormat.setParseBigDecimal(true);
		}
		ParsePosition position = new ParsePosition(0);
		Number number = format.parse(value, position);
		if (number == null || position.getIndex() != value.length()) {
			return null;
		}
		return number instanceof BigDecimal amount ? amount : new BigDecimal(number.toString());
	}
}
