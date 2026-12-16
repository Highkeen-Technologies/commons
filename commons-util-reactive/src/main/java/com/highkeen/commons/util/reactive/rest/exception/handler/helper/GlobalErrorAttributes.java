package com.highkeen.commons.util.reactive.rest.exception.handler.helper;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.webflux.error.DefaultErrorAttributes;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.server.ServerRequest;

import com.highkeen.commons.exception.constant.HttpStatusMap;
import com.highkeen.commons.exception.message.ExceptionMessage;
import com.highkeen.commons.util.DateUtil;
import com.highkeen.commons.util.Pair;
import com.highkeen.commons.util.business.exception.HighkeenException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class GlobalErrorAttributes extends DefaultErrorAttributes{
    
    
    
    
    Pair<HttpStatus,  Map<String, Object>> getErrorAttr(ServerRequest request, 
    	      ErrorAttributeOptions options){
    	
    	Throwable throwable= getError(request);
    	log.info("error class {}",throwable);
        Map<String, Object> map = new LinkedHashMap<>();
        HttpStatus httpStatus=null;
        
        if(throwable.getClass().getName().equals("org.axonframework.messaging.HandlerExecutionException") && throwable.getCause() instanceof HighkeenException) {
        	HighkeenException exception= (HighkeenException) throwable.getCause();
        	map.put("code", exception.getErrorCd());
        	map.put("message", exception.getMessage());
        	httpStatus=HttpStatusMap.getStatus(exception.getClass());
        }
        else if(throwable.getClass().getName().equalsIgnoreCase("org.springframework.security.access.AccessDeniedException")) {
        	map.put("code", ExceptionMessage.UNAUTH.getErrorCd());
        	map.put("message", ExceptionMessage.UNAUTH.getErrorDesc());
			httpStatus=HttpStatus.UNAUTHORIZED;
		}
        else {
        	map.put("code", ExceptionMessage.SERVER_ERROR.getErrorCd());
        	map.put("message",  ExceptionMessage.SERVER_ERROR.getErrorDesc());
        	httpStatus=HttpStatus.INTERNAL_SERVER_ERROR;
        	
        }
        
        map.put("timestamp", DateUtil.getUtcTime());
        
        return Pair.of(httpStatus, map);
    	
    }
    

}
