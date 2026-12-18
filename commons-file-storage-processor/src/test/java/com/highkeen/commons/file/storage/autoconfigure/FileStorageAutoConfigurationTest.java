package com.highkeen.commons.file.storage.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import com.highkeen.commons.file.storage.processor.FileStorageProvider;
import com.highkeen.commons.file.storage.processor.config.FileStorageProviderConfig;
import com.highkeen.commons.file.storage.processor.impl.FileSystemStorageImpl;

class FileStorageAutoConfigurationTest {

	private final ApplicationContextRunner runner = new ApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(FileStorageAutoConfiguration.class));

	@TempDir
	Path base;

	@Test
	void isRegistered() {
		assertThat(ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader()).getCandidates())
				.contains(FileStorageAutoConfiguration.class.getName());
	}

	@Test
	void bindsPropertiesAndCreatesTheStorage() {
		runner.withPropertyValues("com.highkeen.commons.file.storage.provider=FILESYSTEM",
				"com.highkeen.commons.file.storage.uri=" + base,
				"com.highkeen.commons.file.storage.s3.bucket=unused",
				"com.highkeen.commons.file.storage.s3.path-style-access=true").run(context -> {
					FileStorageProviderConfig config = context.getBean(FileStorageProviderConfig.class);
					assertThat(config.getS3().getBucket()).isEqualTo("unused");
					assertThat(config.getS3().isPathStyleAccess()).isTrue();
					assertThat(context.getBean(FileStorageProvider.class).getInstance())
							.isInstanceOf(FileSystemStorageImpl.class);
				});
	}

	@Test
	void startsWithoutAnySettings() {
		runner.run(context -> assertThat(context).hasNotFailed().hasSingleBean(FileStorageProvider.class));
	}
}
