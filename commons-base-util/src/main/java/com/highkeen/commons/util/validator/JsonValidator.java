package com.highkeen.commons.util.validator;

import com.highkeen.commons.exception.message.ExceptionMessage;
import com.highkeen.commons.util.business.exception.HighkeenDataNotFoundException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonValidator implements DataTypeValidator  {
	
	private final ObjectMapper objectMapper =new ObjectMapper(); 
	@Override
	public Object validateAndConvert(Object data, String pattern) {
		if(data ==null) {
			throw new HighkeenDataNotFoundException(ExceptionMessage.VALIDATION_FAILED.getErrorCd(), "Invalid json data");
		}
		
		try {
			return objectMapper.readValue(data.toString(), new TypeReference<Object>() {
			});
		} catch (JsonProcessingException e) {
			throw new HighkeenDataNotFoundException(ExceptionMessage.VALIDATION_FAILED.getErrorCd(), "Invalid json data");
		}
	}

}
