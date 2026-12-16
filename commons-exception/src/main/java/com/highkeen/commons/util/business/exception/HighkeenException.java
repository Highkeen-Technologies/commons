package com.highkeen.commons.util.business.exception;

import lombok.Getter;

@Getter
public class HighkeenException extends RuntimeException {
	
	private static final long serialVersionUID = -2383372022093934318L;

	private String errorCd;
	
	public HighkeenException(String errorCd, String message, Throwable error) {
		super(message,error);
		this.errorCd = errorCd;
	}
	public HighkeenException(String message, Throwable error) {
		super(message,error);
	}
	
	public HighkeenException(Throwable error) {
		super(error);
	}
	
	public HighkeenException(String errorCd, String message) {
		super(message);
		this.errorCd = errorCd;
	}
	
}
