package com.highkeen.commons.util.business.exception;

import lombok.Getter;

@Getter
public class HighkeenOperationLockedException extends HighkeenException {
	
	private static final long serialVersionUID = -2383372022093934318L;

	
	public HighkeenOperationLockedException(String errorCd, String message, Throwable error) {
		super(errorCd, message, error);
	}
	public HighkeenOperationLockedException(String message, Throwable error) {
		super(message,error);
	}
	
	public HighkeenOperationLockedException(Throwable error) {
		super(error);
	}
	
	public HighkeenOperationLockedException(String errorCd, String message) {
		super(errorCd,message);
	}
	
}
