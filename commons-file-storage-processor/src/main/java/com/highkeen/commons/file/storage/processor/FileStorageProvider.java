package com.highkeen.commons.file.storage.processor;

import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Component;
import org.springframework.util.ClassUtils;
import org.springframework.util.StringUtils;

import com.highkeen.commons.file.storage.processor.config.FileStorageProviderConfig;
import com.highkeen.commons.file.storage.processor.config.FileStorageProviderConfig.Provider;
import com.highkeen.commons.file.storage.processor.impl.FileSystemStorageImpl;
import com.highkeen.commons.file.storage.processor.impl.S3StorageImpl;

/**
 * Creates the {@link FileStorage} selected by {@code com.highkeen.commons.file.storage.provider}. The storage is
 * created on first use and shared; an S3 client is closed when the application context shuts down.
 */
@Component
public class FileStorageProvider implements DisposableBean {

	private static final String S3_CLIENT_CLASS = "software.amazon.awssdk.services.s3.S3Client";

	private final FileStorageProviderConfig config;

	private volatile FileStorage storage;

	public FileStorageProvider(FileStorageProviderConfig config) {
		this.config = config;
	}

	/** @return the configured storage, created once */
	public FileStorage getInstance() {
		FileStorage current = storage;
		if (current == null) {
			synchronized (this) {
				current = storage;
				if (current == null) {
					current = create();
					storage = current;
				}
			}
		}
		return current;
	}

	private FileStorage create() {
		Provider provider = config.getProvider();
		if (provider == null) {
			throw new IllegalStateException("com.highkeen.commons.file.storage.provider is not set (FILESYSTEM or S3)");
		}
		return switch (provider) {
		case FILESYSTEM -> {
			if (!StringUtils.hasText(config.getUri())) {
				throw new IllegalStateException(
						"com.highkeen.commons.file.storage.uri (the base directory) is required for FILESYSTEM");
			}
			yield new FileSystemStorageImpl(config.getUri());
		}
		case S3 -> {
			if (!ClassUtils.isPresent(S3_CLIENT_CLASS, getClass().getClassLoader())) {
				throw new IllegalStateException(
						"Provider S3 needs the AWS SDK: add the dependency software.amazon.awssdk:s3");
			}
			if (!StringUtils.hasText(config.getS3().getBucket())) {
				throw new IllegalStateException("com.highkeen.commons.file.storage.s3.bucket is required for S3");
			}
			yield S3StorageImpl.create(config.getS3());
		}
		};
	}

	@Override
	public void destroy() throws Exception {
		if (storage instanceof AutoCloseable closeable) {
			closeable.close();
		}
	}
}
