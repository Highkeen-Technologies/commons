package com.highkeen.commons.file.storage.processor.cnfg;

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
public class FileStorageProviderCnfg {

	@NotNull
	private Provider provider;
	@NotNull @NotEmpty
	private String uri;
	private String s3UserName;
	private String s3Password;

	public enum Provider {

		FILESYSTEM, AMAZONS3
	}

}
