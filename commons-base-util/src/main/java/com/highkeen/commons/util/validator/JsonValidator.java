package com.highkeen.commons.util.validator;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Parses a JSON string into {@code Map} / {@code List} / scalar values. */
public class JsonValidator implements DataTypeValidator {

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Override
	public Object validateAndConvert(Object data, String pattern) {
		if (data == null) {
			throw ValidationFailures.invalid("Invalid json data");
		}
		try {
			return objectMapper.readValue(data.toString(), new TypeReference<Object>() {
			});
		} catch (JsonProcessingException e) {
			throw ValidationFailures.invalid("Invalid json data", e);
		}
	}
}
