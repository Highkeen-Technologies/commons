package com.highkeen.commons.util.validator;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/** Parses a JSON string into {@code Map} / {@code List} / scalar values. */
public class JsonValidator implements DataTypeValidator {

	private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

	@Override
	public Object validateAndConvert(Object data, String pattern) {
		if (data == null) {
			throw ValidationFailures.invalid("Invalid json data");
		}
		try {
			return JSON_MAPPER.readValue(data.toString(), new TypeReference<Object>() {
			});
		} catch (JacksonException e) {
			throw ValidationFailures.invalid("Invalid json data", e);
		}
	}
}
