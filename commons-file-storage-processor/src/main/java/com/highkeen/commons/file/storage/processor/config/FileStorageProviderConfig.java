package com.highkeen.commons.file.storage.processor.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "com.highkeen.commons.file.storage")
@Configuration
public class FileStorageProviderConfig {

	@NotNull
	private Provider provider;
	@NotNull @NotEmpty
	private String uri;

	public enum Provider {

		FILESYSTEM
	}

}
