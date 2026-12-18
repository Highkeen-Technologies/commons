package com.highkeen.commons.generator.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import com.highkeen.commons.generator.CodeGenerationUtil;

class GeneratorAutoConfigurationTest {

	private final ApplicationContextRunner runner = new ApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(GeneratorAutoConfiguration.class));

	@Test
	void isRegistered() {
		assertThat(ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader()).getCandidates())
				.contains(GeneratorAutoConfiguration.class.getName());
	}

	@Test
	void providesCodeGenerator() {
		runner.run(context -> assertThat(context.getBean(CodeGenerationUtil.class).getCode("PL")).matches("PL\\d{6}"));
	}

	@Test
	void backsOffForUserBean() {
		CodeGenerationUtil own = new CodeGenerationUtil();
		runner.withBean(CodeGenerationUtil.class, () -> own)
				.run(context -> assertThat(context).getBean(CodeGenerationUtil.class).isSameAs(own));
	}
}
