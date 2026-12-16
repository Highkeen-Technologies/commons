package com.highkeen.commons.util.reactive.rest.exception.handler;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.axonframework.commandhandling.CommandExecutionException;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.webflux.autoconfigure.error.AbstractErrorWebExceptionHandler;
import org.springframework.boot.webflux.error.ErrorAttributes;
import org.springframework.context.ApplicationContext;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.highkeen.commons.exception.constant.HttpStatusMap;
import com.highkeen.commons.exception.message.ExceptionMessage;
import com.highkeen.commons.util.DateUtil;
import com.highkeen.commons.util.business.exception.HighkeenException;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class HighkeenReactiveExceptionHandler extends AbstractErrorWebExceptionHandler {

//	public HighkeenReactiveExceptionHandler(ErrorAttributes errorAttributes,Resources resources,
//			ApplicationContext applicationContext,ServerCodecConfigurer configurer) {
//		super(errorAttributes, resources, applicationContext);
//		setMessageWriters(configurer.getWriters());
//	}
	
	public HighkeenReactiveExceptionHandler(ErrorAttributes errorAttributes, WebProperties webProperties, ApplicationContext applicationContext,ServerCodecConfigurer configurer) {
        super(errorAttributes, webProperties.getResources(), applicationContext);
        setMessageWriters(configurer.getWriters());
    }

	@Override
	protected RouterFunction<ServerResponse> getRoutingFunction(ErrorAttributes errorAttributes) {

		return RouterFunctions.route(RequestPredicates.all(), this::renderErrorResponse);
	}

	private Mono<ServerResponse> renderErrorResponse(ServerRequest request) {

		Throwable throwable = getError(request);
		log.error("error class {}", throwable);
		Map<String, Object> map = new LinkedHashMap<>();
		HttpStatus httpStatus = null;
		log.info("Class name {}", throwable.getClass().getName());
		if (throwable.getClass().getName()
		.equalsIgnoreCase("org.axonframework.commandhandling.CommandExecutionException")) {
			Optional<Object> details=((CommandExecutionException)throwable).getDetails();
			
			HighkeenException exception =details.filter(e -> e instanceof HighkeenException)
					.map(HighkeenException.class::cast)
					.orElse(null);
			if(exception != null) {
				map.put("code", exception.getErrorCd());
				map.put("message", exception.getMessage());
				httpStatus = HttpStatusMap.getStatus(exception.getClass());
			}
			else {
				map.put("code", ExceptionMessage.SERVER_ERROR.getErrorCd());
				map.put("message", ExceptionMessage.SERVER_ERROR.getErrorDesc());
				httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
			}
			
		} else if (throwable.getClass().getName()
				.equalsIgnoreCase("org.springframework.security.access.AccessDeniedException")) {
			map.put("code", ExceptionMessage.UNAUTH.getErrorCd());
			map.put("message", ExceptionMessage.UNAUTH.getErrorDesc());
			httpStatus = HttpStatus.UNAUTHORIZED;
		}else if (throwable instanceof HighkeenException) {
			HighkeenException exception = (HighkeenException)throwable;
			map.put("code", exception.getErrorCd());
			map.put("message", exception.getMessage());
			httpStatus = HttpStatusMap.getStatus(exception.getClass());
		}else {
			map.put("code", ExceptionMessage.SERVER_ERROR.getErrorCd());
			map.put("message", ExceptionMessage.SERVER_ERROR.getErrorDesc());
			httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;

		}

		map.put("timestamp", DateUtil.getUtcTime());

		return ServerResponse.status(httpStatus).contentType(MediaType.APPLICATION_JSON)
				.body(BodyInserters.fromValue(map));
	}
	
	


}
