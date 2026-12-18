package com.highkeen.commons.file.storage.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import com.highkeen.commons.file.storage.processor.FileStorageProvider;
import com.highkeen.commons.file.storage.processor.config.FileStorageProviderConfig;

/**
 * Binds {@code com.highkeen.commons.file.storage.*} and provides {@link FileStorageProvider}. The storage itself is
 * created on the first {@code getInstance()} call, so an application that never uses it needs no settings.
 */
@AutoConfiguration
@EnableConfigurationProperties(FileStorageProviderConfig.class)
public class FileStorageAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean
	FileStorageProvider fileStorageProvider(FileStorageProviderConfig config) {
		return new FileStorageProvider(config);
	}
}
