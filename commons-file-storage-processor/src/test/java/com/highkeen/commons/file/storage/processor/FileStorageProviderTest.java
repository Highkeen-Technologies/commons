package com.highkeen.commons.file.storage.processor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.highkeen.commons.file.storage.processor.config.FileStorageProviderConfig;
import com.highkeen.commons.file.storage.processor.config.FileStorageProviderConfig.Provider;
import com.highkeen.commons.file.storage.processor.impl.FileSystemStorageImpl;
import com.highkeen.commons.file.storage.processor.impl.S3StorageImpl;

class FileStorageProviderTest {

	@TempDir
	Path base;

	private static FileStorageProviderConfig config(Provider provider) {
		FileStorageProviderConfig config = new FileStorageProviderConfig();
		config.setProvider(provider);
		return config;
	}

	@Test
	void fileSystemStorageIsCreatedOnce() {
		FileStorageProviderConfig config = config(Provider.FILESYSTEM);
		config.setUri(base.toString());
		FileStorageProvider provider = new FileStorageProvider(config);

		assertThat(provider.getInstance()).isInstanceOf(FileSystemStorageImpl.class)
				.isSameAs(provider.getInstance());
	}

	@Test
	void s3StorageIsBuiltFromProperties() throws Exception {
		FileStorageProviderConfig config = config(Provider.S3);
		config.getS3().setBucket("docs");
		config.getS3().setRegion("ap-south-1");
		config.getS3().setEndpoint("http://localhost:9000");
		config.getS3().setPathStyleAccess(true);
		FileStorageProvider provider = new FileStorageProvider(config);

		assertThat(provider.getInstance()).isInstanceOf(S3StorageImpl.class);
		provider.destroy(); // closes the client it created
	}

	@Test
	void missingSettingsAreClearErrors() {
		assertThatThrownBy(() -> new FileStorageProvider(new FileStorageProviderConfig()).getInstance())
				.hasMessageContaining("provider is not set");
		assertThatThrownBy(() -> new FileStorageProvider(config(Provider.FILESYSTEM)).getInstance())
				.hasMessageContaining("uri");
		assertThatThrownBy(() -> new FileStorageProvider(config(Provider.S3)).getInstance())
				.hasMessageContaining("s3.bucket");
	}
}
