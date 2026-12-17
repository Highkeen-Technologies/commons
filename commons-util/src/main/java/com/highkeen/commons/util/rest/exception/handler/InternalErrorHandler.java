package com.highkeen.commons.util.rest.exception.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.highkeen.commons.util.DateUtil;
import com.highkeen.commons.util.rest.api.model.ResponseMessage;

@ControllerAdvice
@RestController
@Order(Ordered.LOWEST_PRECEDENCE)
public class InternalErrorHandler extends ResponseEntityExceptionHandler {
	private static final Logger LOGGER = LoggerFactory.getLogger(InternalErrorHandler.class);
	@ExceptionHandler(Exception.class)
	public final ResponseEntity<ResponseMessage> handleInternalErrorException(Exception ex,
			WebRequest request) {
		
		ResponseMessage errorDetails  = null;
		
		if(ex.getClass().getName().equalsIgnoreCase("org.springframework.security.access.AccessDeniedException")) {
			errorDetails = ResponseMessage.builder().withMessage("Unauthorized Access")
					.withTimestamp(DateUtil.getUtcTime()).build();
			return new ResponseEntity<>(errorDetails, HttpStatus.UNAUTHORIZED);
		}
		LOGGER.error("unheld exception", ex);
		errorDetails = ResponseMessage.builder().withMessage("Internal server error")
				.withTimestamp(DateUtil.getUtcTime()).build();
		return new ResponseEntity<>(errorDetails, HttpStatus.INTERNAL_SERVER_ERROR);
	}
	
	

}
