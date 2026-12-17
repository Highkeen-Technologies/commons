package com.highkeen.commons.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;

@Configuration
public class JacksonConfiguration {

	@Autowired
	public void registerPageDeserializer(ObjectMapper objectMapper) {
		objectMapper.registerModule(new PageModule());
	}
	
	@Autowired
	public void updateConfiguration(ObjectMapper objectMapper) {
		objectMapper.registerModule(new Jdk8Module());
	}
}
