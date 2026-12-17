package com.highkeen.commons.util.business.exception;

import lombok.Getter;

@Getter
public class HighkeenInternalErrorException extends HighkeenException {
	
	private static final long serialVersionUID = -2383372022093934318L;

	
	public HighkeenInternalErrorException(String errorCd, String message, Throwable error) {
		super(errorCd, message, error);
	}
	public HighkeenInternalErrorException(String message, Throwable error) {
		super(message,error);
	}
	
	public HighkeenInternalErrorException(Throwable error) {
		super(error);
	}
	
	public HighkeenInternalErrorException(String errorCd, String message) {
		super(errorCd,message);
	}
	
}
