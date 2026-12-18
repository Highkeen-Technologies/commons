package com.highkeen.commons.util.reactive.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication.Type;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webflux.error.ErrorAttributes;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.http.codec.ServerCodecConfigurer;

import com.highkeen.commons.util.reactive.rest.exception.handler.HighkeenReactiveExceptionHandler;

/**
 * In a reactive web application, replaces Spring Boot's error handler with {@link HighkeenReactiveExceptionHandler},
 * which renders {@code {code, message, timestamp}} JSON. Runs before Boot's {@code ErrorWebFluxAutoConfiguration}, so
 * Boot's default handler backs off. Backs off itself if the application defines its own
 * {@code HighkeenReactiveExceptionHandler}.
 */
@AutoConfiguration(beforeName = "org.springframework.boot.webflux.autoconfigure.error.ErrorWebFluxAutoConfiguration")
@ConditionalOnWebApplication(type = Type.REACTIVE)
@EnableConfigurationProperties(WebProperties.class)
public class HighkeenWebFluxErrorAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean
	HighkeenReactiveExceptionHandler highkeenReactiveExceptionHandler(ErrorAttributes errorAttributes,
			WebProperties webProperties, ApplicationContext applicationContext, ServerCodecConfigurer configurer) {
		return new HighkeenReactiveExceptionHandler(errorAttributes, webProperties, applicationContext, configurer);
	}
}
