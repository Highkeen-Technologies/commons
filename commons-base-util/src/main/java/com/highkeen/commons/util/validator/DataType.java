package com.highkeen.commons.util.validator;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum DataType {

	STRING(new StringValidator(), "ERR-VALIDATION-FAILED-01", "Invalid string data"),
	BOOLEAN(new BooleanDataTypeValidator(), "ERR-VALIDATION-02", "Invalid boolean data"),
	DATE(new DateDataTypeValidator(), "ERR-VALIDATION-DATE-03", "Invalid date"),
	LONG(new LongDataTypeValidator(), "ERR-VALIDATION-LONG-04", "Invalid number"),
	DOUBLE(new DoubleDataTypeValidator(), "ERR-VALIDATION-DOUBLE-05", "Invalid number"),
	PAN(new PanValidator(),"ERR-VALIDATION-PAN-06","Invalid pan number"),
	JSON(new JsonValidator(),"ERR-VALIDATION-JSON-08","Invalid json"),
	CURRENCY(new CurrencyValidator(),"ERR-VALIDATION-CURRENCY-10","Invalid currency"),
	EMAIL(new EmailValidator(),"ERR-VALIDATION-EMAIL-10","Invalid email");
//	DOUBLE("double"), 
//	LONG("long"), 
//	PAN("panregex"),
//	AADHAR("aadharregex"), 
//	PHONE("phoneregex"),s
//	ADDRESS("phoneregex"),
//	CIVIL_SCORE("");

	private DataTypeValidator dataTypeValidator;
	private String validationErrorCode;
	private String validationErrorMessage;

}
