package com.highkeen.commons.util.rest.exception.handler;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.highkeen.commons.util.rest.api.model.ResponseMessage;
import com.highkeen.commons.util.rest.exception.RestException;

@ControllerAdvice
@RestController
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RestExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler(RestException.class)
	public final ResponseEntity<ResponseMessage> handleRestException(RestException ex,
			WebRequest request) {
		
		return ex.getResponseEntity();
	}


  
}
