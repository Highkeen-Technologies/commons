package com.highkeen.commons.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class JsonUtil {

	@Autowired
	private ObjectMapper objectMapper;
	
	
	public Object convertHierarchyToJSON(String  json, Class<?> clazz) {
		String data = null;
		try {
			return objectMapper.readValue(json, clazz);
		} catch (JsonProcessingException e) {
			log.error("error processing json to object ", e);
		}
		return data;
	}
	
	public String convertHierarchyToJSON(Object object) {
		String json = null;
		try {
			json = objectMapper.writeValueAsString(object);
		} catch (JsonProcessingException e) {
			log.error("error processing json", e);
		}
		return json;
	}
	
}
