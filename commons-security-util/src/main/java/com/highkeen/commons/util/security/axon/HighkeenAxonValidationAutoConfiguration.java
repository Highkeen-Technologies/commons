package com.highkeen.commons.util.security.axon;

import org.axonframework.messaging.commandhandling.CommandMessage;
import org.axonframework.messaging.core.MessageDispatchInterceptor;
import org.axonframework.messaging.core.interception.BeanValidationInterceptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import jakarta.validation.ValidatorFactory;

/**
 * Validates command payloads with Jakarta Bean Validation (e.g. {@code @NotBlank} on command fields) before they
 * are dispatched. Active when a {@link ValidatorFactory} bean exists, which Spring Boot provides once
 * {@code spring-boot-starter-validation} is on the classpath.
 */
@AutoConfiguration(afterName = "org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration")
@ConditionalOnClass({ CommandMessage.class, ValidatorFactory.class })
public class HighkeenAxonValidationAutoConfiguration {

	@Bean
	@ConditionalOnBean(ValidatorFactory.class)
	@ConditionalOnMissingBean(name = "commandBeanValidationInterceptor")
	MessageDispatchInterceptor<CommandMessage> commandBeanValidationInterceptor(ValidatorFactory validatorFactory) {
		return new BeanValidationInterceptor<>(validatorFactory);
	}
}
