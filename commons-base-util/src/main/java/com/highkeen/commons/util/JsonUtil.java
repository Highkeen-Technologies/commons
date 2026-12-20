package com.highkeen.commons.util;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/**
 * Converts between objects and JSON with the application's Jackson {@code JsonMapper}. Errors are logged and
 * {@code null} is returned. Auto-configured as a bean by {@code HighkeenJacksonAutoConfiguration}.
 */
@Slf4j
public class JsonUtil {

	private final JsonMapper jsonMapper;

	public JsonUtil(JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	public Object convertHierarchyToJSON(String json, Class<?> clazz) {
		try {
			return jsonMapper.readValue(json, clazz);
		} catch (JacksonException e) {
			log.error("error processing json to object ", e);
			return null;
		}
	}

	public String convertHierarchyToJSON(Object object) {
		try {
			return jsonMapper.writeValueAsString(object);
		} catch (JacksonException e) {
			log.error("error processing json", e);
			return null;
		}
	}
}
