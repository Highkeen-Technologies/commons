package com.highkeen.commons.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

/**
 * Converts between objects and JSON with the application's Jackson {@code ObjectMapper}. Errors are logged and
 * {@code null} is returned. Auto-configured as a bean by {@code HighkeenJacksonAutoConfiguration}.
 */
@Slf4j
public class JsonUtil {

	private final ObjectMapper objectMapper;

	public JsonUtil(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}
	
	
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
