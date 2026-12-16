package com.highkeen.commons.exception.constant;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;

import com.highkeen.commons.util.business.exception.HighkeenDataNotFoundException;
import com.highkeen.commons.util.business.exception.HighkeenException;
import com.highkeen.commons.util.business.exception.HighkeenInternalErrorException;
import com.highkeen.commons.util.business.exception.HighkeenOperationLockedException;

public abstract class HttpStatusMap {

	private static final Map<Class<? extends HighkeenException>,HttpStatus> HTTP_STATUS_MAP;
	private static final Map<HttpStatus,Class<? extends HighkeenException>> HTTP_STATUS_TO_EXCEPTION_MAP;
	static{
		HTTP_STATUS_MAP=new HashMap<>();
		HTTP_STATUS_MAP.put(HighkeenException.class, HttpStatus.BAD_REQUEST);
		HTTP_STATUS_MAP.put(HighkeenDataNotFoundException.class, HttpStatus.NOT_FOUND);
		HTTP_STATUS_MAP.put(HighkeenOperationLockedException.class, HttpStatus.LOCKED);
		HTTP_STATUS_TO_EXCEPTION_MAP=HTTP_STATUS_MAP.entrySet()
				.stream()
				.collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));
		
	}
	
	public static HttpStatus getStatus(Class<? extends HighkeenException> classz) {
		return HTTP_STATUS_MAP.getOrDefault(classz, HttpStatus.BAD_REQUEST);
	}
	
	
	public static HighkeenException getExceptionObject(HttpStatus httpStatus,String code,String message) {
		Class<? extends HighkeenException> clazz=HTTP_STATUS_TO_EXCEPTION_MAP.getOrDefault(httpStatus, HighkeenException.class);
		try {
			return clazz.getDeclaredConstructor(String.class,String.class).newInstance(code,message);
		} catch (Exception e) {
			return new HighkeenInternalErrorException(code, message);
		}	
	}
}
