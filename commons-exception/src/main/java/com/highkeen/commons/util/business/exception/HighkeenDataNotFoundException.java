package com.highkeen.commons.util.business.exception;

import lombok.Getter;

@Getter
public class HighkeenDataNotFoundException extends HighkeenException {
	
	private static final long serialVersionUID = -2383372022093934318L;

	
	public HighkeenDataNotFoundException(String errorCd, String message, Throwable error) {
		super(errorCd, message, error);
	}
	public HighkeenDataNotFoundException(String message, Throwable error) {
		super(message,error);
	}
	
	public HighkeenDataNotFoundException(Throwable error) {
		super(error);
	}
	
	public HighkeenDataNotFoundException(String errorCd, String message) {
		super(errorCd,message);
	}
	
}
