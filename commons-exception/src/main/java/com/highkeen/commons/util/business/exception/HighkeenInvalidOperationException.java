package com.highkeen.commons.util.business.exception;

import lombok.Getter;

@Getter
public class HighkeenInvalidOperationException extends HighkeenException {
	
	private static final long serialVersionUID = -2383372022093934315L;

	
	public HighkeenInvalidOperationException(String errorCd, String message, Throwable error) {
		super(errorCd, message, error);
	}
	public HighkeenInvalidOperationException(String message, Throwable error) {
		super(message,error);
	}
	
	public HighkeenInvalidOperationException(Throwable error) {
		super(error);
	}
	
	public HighkeenInvalidOperationException(String errorCd, String message) {
		super(errorCd,message);
	}
	
}
