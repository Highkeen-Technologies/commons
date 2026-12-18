package com.highkeen.commons.util.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.highkeen.commons.util.JsonUtil;
import com.highkeen.commons.util.PageModule;

/**
 * Registers {@link PageModule} with Spring Boot's Jackson 2 {@code ObjectMapper} (Boot adds every Jackson
 * {@code Module} bean to it), so Spring Data {@code Page} JSON can be read back into {@code PageImpl}. Also provides a
 * {@link JsonUtil} bean.
 */
@AutoConfiguration(afterName = "org.springframework.boot.jackson2.autoconfigure.Jackson2AutoConfiguration")
@ConditionalOnClass(ObjectMapper.class)
public class HighkeenJacksonAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean
	PageModule highkeenPageModule() {
		return new PageModule();
	}

	@Bean
	@ConditionalOnMissingBean
	@ConditionalOnBean(ObjectMapper.class)
	JsonUtil jsonUtil(ObjectMapper objectMapper) {
		return new JsonUtil(objectMapper);
	}
}
