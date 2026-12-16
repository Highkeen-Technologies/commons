package com.highkeen.commons.util.rest.exception.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.highkeen.commons.exception.constant.HttpStatusMap;
import com.highkeen.commons.util.DateUtil;
import com.highkeen.commons.util.business.exception.HighkeenException;
import com.highkeen.commons.util.rest.api.model.ResponseMessage;

@ControllerAdvice
@RestController
@Order(Ordered.HIGHEST_PRECEDENCE)
public class HighkeenExceptionHandler extends ResponseEntityExceptionHandler {

	private static Logger LOGGER = LoggerFactory.getLogger(HighkeenExceptionHandler.class);
	
	@ExceptionHandler(HighkeenException.class)
	public final ResponseEntity<ResponseMessage> handleInternalErrorException(HighkeenException ex, WebRequest request) {
		LOGGER.error("Exception: ", ex);
		ResponseMessage errorDetails = ResponseMessage.builder().withMessage(ex.getMessage()).withCode(ex.getErrorCd())
				.withTimestamp(DateUtil.getUtcTime()).build();
		return new ResponseEntity<>(errorDetails, HttpStatusMap.getStatus(ex.getClass()));
	}

}
