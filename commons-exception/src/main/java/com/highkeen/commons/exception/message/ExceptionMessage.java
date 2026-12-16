package com.highkeen.commons.exception.message;

public enum ExceptionMessage {
	DATA_NOT_FOUND("ERR-01","Data not found"),
	INVALID_DATA("ERR-02",""),
	INVALID_OPERATION("ERR-03","Operation not allowed"),
	FAILED_OPERATION("ERR-04","Operation failed"),
	MISSING_PARAMETER("ERR-05","Missing parameter"),
	SQL_ERROR("ERR-06","SQL Exception"),
	UNAUTH("ERR-07","Unauthorized"),
	SERVER_ERROR("ERR-08","Internal server error"),
	UNIQUE_CONSTRAINT_ERROR("ERR-09",""),
	VALIDATION_FAILED("ERR-10","Validation Failed");
	private final String errorCd;
	private final String errorDesc;
	
	ExceptionMessage(String errorCd, String errorDesc){
		this.errorCd = errorCd;
		this.errorDesc = errorDesc;
	}

	public String getErrorCd() {
		return errorCd;
	}
	public String getErrorDesc() {
		return errorDesc;
	}
	
}
