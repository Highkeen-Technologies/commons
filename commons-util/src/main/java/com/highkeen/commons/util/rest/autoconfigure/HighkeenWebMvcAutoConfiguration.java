package com.highkeen.commons.util.rest.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication.Type;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.highkeen.commons.util.FileUploadUtil;
import com.highkeen.commons.util.rest.exception.handler.HighkeenExceptionHandler;
import com.highkeen.commons.util.rest.exception.handler.InternalErrorHandler;
import com.highkeen.commons.util.rest.exception.handler.RestExceptionHandler;

/**
 * In a servlet web application, registers the {@code @ControllerAdvice} exception handlers that turn exceptions into
 * {@code ResponseMessage} JSON: {@link HighkeenExceptionHandler} and {@link RestExceptionHandler} first,
 * {@link InternalErrorHandler} as the catch-all. Also provides {@link FileUploadUtil} when {@code value.from.file} is
 * set. Each bean backs off if the application defines its own.
 */
@AutoConfiguration
public class HighkeenWebMvcAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean
	@ConditionalOnProperty("value.from.file")
	FileUploadUtil fileUploadUtil() {
		return new FileUploadUtil();
	}

	@Configuration(proxyBeanMethods = false)
	@ConditionalOnWebApplication(type = Type.SERVLET)
	static class ExceptionHandlers {

		@Bean
		@ConditionalOnMissingBean
		HighkeenExceptionHandler highkeenExceptionHandler() {
			return new HighkeenExceptionHandler();
		}

		@Bean
		@ConditionalOnMissingBean
		RestExceptionHandler restExceptionHandler() {
			return new RestExceptionHandler();
		}

		@Bean
		@ConditionalOnMissingBean
		InternalErrorHandler internalErrorHandler() {
			return new InternalErrorHandler();
		}
	}
}
