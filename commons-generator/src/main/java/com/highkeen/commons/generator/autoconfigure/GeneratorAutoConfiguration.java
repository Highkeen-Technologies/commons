package com.highkeen.commons.generator.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import com.highkeen.commons.generator.CodeGenerationUtil;

/** Provides a {@link CodeGenerationUtil} bean. */
@AutoConfiguration
public class GeneratorAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean
	CodeGenerationUtil codeGenerationUtil() {
		return new CodeGenerationUtil();
	}
}
