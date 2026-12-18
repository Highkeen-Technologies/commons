package com.highkeen.commons.util.rest.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

import com.highkeen.commons.util.FileUploadUtil;
import com.highkeen.commons.util.rest.exception.handler.HighkeenExceptionHandler;
import com.highkeen.commons.util.rest.exception.handler.InternalErrorHandler;
import com.highkeen.commons.util.rest.exception.handler.RestExceptionHandler;

class HighkeenWebMvcAutoConfigurationTest {

	private final AutoConfigurations config = AutoConfigurations.of(HighkeenWebMvcAutoConfiguration.class);

	@Test
	void isRegistered() {
		assertThat(ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader()).getCandidates())
				.contains(HighkeenWebMvcAutoConfiguration.class.getName());
	}

	@Test
	void servletAppGetsTheExceptionHandlers() {
		new WebApplicationContextRunner().withConfiguration(config).run(context -> assertThat(context)
				.hasSingleBean(HighkeenExceptionHandler.class)
				.hasSingleBean(RestExceptionHandler.class)
				.hasSingleBean(InternalErrorHandler.class)
				.doesNotHaveBean(FileUploadUtil.class));
	}

	@Test
	void nonWebAppGetsNoHandlers() {
		new ApplicationContextRunner().withConfiguration(config)
				.run(context -> assertThat(context).doesNotHaveBean(HighkeenExceptionHandler.class));
	}

	@Test
	void ownHandlerReplacesTheLibraryOne() {
		InternalErrorHandler own = new InternalErrorHandler();
		new WebApplicationContextRunner().withConfiguration(config).withBean(InternalErrorHandler.class, () -> own)
				.run(context -> assertThat(context).getBean(InternalErrorHandler.class).isSameAs(own));
	}

	@Test
	void fileUploadUtilNeedsItsDirectory() {
		new ApplicationContextRunner().withConfiguration(config).withPropertyValues("value.from.file=/tmp/uploads")
				.run(context -> assertThat(context).hasSingleBean(FileUploadUtil.class));
	}
}
