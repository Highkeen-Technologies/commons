package com.highkeen.commons.util.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import com.highkeen.commons.util.JsonUtil;
import com.highkeen.commons.util.PageModule;

import tools.jackson.databind.json.JsonMapper;

/**
 * Registers {@link PageModule} with Spring Boot's Jackson 3 {@code JsonMapper} (Boot adds every {@code JacksonModule}
 * bean to it), so Spring Data {@code Page} JSON can be read back into {@code PageImpl}. Also provides a
 * {@link JsonUtil} bean.
 */
@AutoConfiguration(afterName = "org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration")
@ConditionalOnClass(JsonMapper.class)
public class HighkeenJacksonAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean
	PageModule highkeenPageModule() {
		return new PageModule();
	}

	@Bean
	@ConditionalOnMissingBean
	@ConditionalOnBean(JsonMapper.class)
	JsonUtil jsonUtil(JsonMapper jsonMapper) {
		return new JsonUtil(jsonMapper);
	}
}
