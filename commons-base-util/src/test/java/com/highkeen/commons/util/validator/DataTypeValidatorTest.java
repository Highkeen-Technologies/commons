package com.highkeen.commons.util.validator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.highkeen.commons.util.business.exception.HighkeenException;
import com.highkeen.commons.util.vo.Field;

class DataTypeValidatorTest {

	private static Object convert(DataType type, Object value, String pattern) {
		return type.getDataTypeValidator().validateAndConvert(value, pattern);
	}

	private static void assertInvalid(DataType type, Object value, String pattern) {
		assertThatThrownBy(() -> convert(type, value, pattern)).isInstanceOf(HighkeenException.class)
				.extracting(e -> ((HighkeenException) e).getErrorCd()).isEqualTo("ERR-10");
	}

	@Test
	void stringEnforcesRegexWhenGiven() {
		assertThat(convert(DataType.STRING, "AB12", "[A-Z]{2}[0-9]{2}")).isEqualTo("AB12");
		assertThat(convert(DataType.STRING, "anything", null)).isEqualTo("anything");
		assertInvalid(DataType.STRING, "ab12", "[A-Z]{2}[0-9]{2}");
		assertInvalid(DataType.STRING, null, null);
	}

	@Test
	void pan() {
		assertThat(convert(DataType.PAN, "ABCDE1234F", null)).isEqualTo("ABCDE1234F");
		assertInvalid(DataType.PAN, "ABCDE1234", null);
		assertInvalid(DataType.PAN, "abcde1234f", null);
	}

	@ParameterizedTest
	@ValueSource(strings = { "asha.rao@example.co.in", "a+tag@mail.example.com", "x_y%z@domain.io" })
	void validEmails(String email) {
		assertThat(convert(DataType.EMAIL, email, null)).isEqualTo(email);
	}

	@ParameterizedTest
	@ValueSource(strings = { "not-an-email", "a@b", "@example.com", "a@example.", "a b@example.com" })
	void invalidEmails(String email) {
		assertInvalid(DataType.EMAIL, email, null);
	}

	@Test
	void longAcceptsIntegralValuesOfAnyType() {
		assertThat(convert(DataType.LONG, 7, null)).isEqualTo(7L);
		assertThat(convert(DataType.LONG, 7L, null)).isEqualTo(7L);
		assertThat(convert(DataType.LONG, 7.0d, null)).isEqualTo(7L);
		assertThat(convert(DataType.LONG, " 42 ", null)).isEqualTo(42L);
		assertThat(convert(DataType.LONG, "9876543210", null)).isEqualTo(9876543210L);
	}

	@Test
	void longRejectsFractionsAndText() {
		assertInvalid(DataType.LONG, 7.5d, null);
		assertInvalid(DataType.LONG, "7.5", null);
		assertInvalid(DataType.LONG, "abc", null);
		assertInvalid(DataType.LONG, "99999999999999999999", null);
		assertInvalid(DataType.LONG, true, null);
	}

	@Test
	void doubleConvertsNumbersAndRejectsText() {
		assertThat(convert(DataType.DOUBLE, "12.5", null)).isEqualTo(12.5d);
		assertThat(convert(DataType.DOUBLE, 3, null)).isEqualTo(3.0d);
		assertInvalid(DataType.DOUBLE, "abc", null);
		assertInvalid(DataType.DOUBLE, "NaN", null);
		assertInvalid(DataType.DOUBLE, "Infinity", null);
	}

	@Test
	void dateDefaultPatternIsDayMonthYear() {
		Date date = (Date) convert(DataType.DATE, "21-04-1990", null);
		assertThat(date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate()).isEqualTo(LocalDate.of(1990, 4, 21));
	}

	@Test
	void dateIsStrict() {
		assertThat(convert(DataType.DATE, "1990-04-21", "yyyy-MM-dd")).isInstanceOf(Date.class);
		assertInvalid(DataType.DATE, "31-02-2024", null);
		assertInvalid(DataType.DATE, "21-04-1990 garbage", null);
		assertInvalid(DataType.DATE, "1990-04-21", null);
	}

	@Test
	void currencyAcceptsPlainNumbersAndSymbols() {
		assertThat(convert(DataType.CURRENCY, "1250.50", null)).isEqualTo(new BigDecimal("1250.50"));
		assertThat(convert(DataType.CURRENCY, "1,250.50", null)).isEqualTo(new BigDecimal("1250.50"));
		assertThat(convert(DataType.CURRENCY, "₹1,250.50", null)).isEqualTo(new BigDecimal("1250.50"));
		assertThat(convert(DataType.CURRENCY, "$1,250.50", "en_US")).isEqualTo(new BigDecimal("1250.50"));
		assertThat(convert(DataType.CURRENCY, 99, null)).isEqualTo(new BigDecimal("99"));
		assertInvalid(DataType.CURRENCY, "12 rupees", null);
		assertInvalid(DataType.CURRENCY, "", null);
	}

	@Test
	void booleanRejectsAnythingButTrueOrFalse() {
		assertThat(convert(DataType.BOOLEAN, "TRUE", null)).isEqualTo(true);
		assertThat(convert(DataType.BOOLEAN, " false ", null)).isEqualTo(false);
		assertInvalid(DataType.BOOLEAN, "yes", null);
	}

	@Test
	void json() {
		assertThat(convert(DataType.JSON, "{\"plan\":\"GOLD\"}", null)).isEqualTo(Map.of("plan", "GOLD"));
		assertInvalid(DataType.JSON, "{broken", null);
	}

	@Test
	void basicFieldValidatorTreatsBlankAsMissing() {
		Field required = Field.builder().name("SUM_INSURED").required(true).dataType(DataType.DOUBLE)
				.sourceApiId(Optional.empty()).customValues(List.of()).build();
		Field optional = Field.builder().name("SUM_INSURED").required(false).dataType(DataType.DOUBLE)
				.sourceApiId(Optional.empty()).customValues(List.of()).build();

		assertThat(BasicFieldValidator.valid(required, "500000")).isEqualTo(500000.0d);
		assertThat(BasicFieldValidator.valid(optional, " ")).isNull();
		assertThat(BasicFieldValidator.valid(optional, null)).isNull();
		assertThatThrownBy(() -> BasicFieldValidator.valid(required, "")).isInstanceOf(HighkeenException.class)
				.hasMessageContaining("SUM_INSURED is required");
		assertThatThrownBy(() -> BasicFieldValidator.valid(optional, "abc")).isInstanceOf(HighkeenException.class);
	}
}
