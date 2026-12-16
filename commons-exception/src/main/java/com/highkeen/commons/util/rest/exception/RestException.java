package com.highkeen.commons.util.rest.exception;

import org.springframework.http.ResponseEntity;

import com.highkeen.commons.util.rest.api.model.ResponseMessage;

import lombok.Getter;



@Getter
public class RestException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	ResponseEntity<ResponseMessage> responseEntity;

	public RestException(ResponseEntity<ResponseMessage> responseEntity) {
		super();
		this.responseEntity = responseEntity;
	}

}
