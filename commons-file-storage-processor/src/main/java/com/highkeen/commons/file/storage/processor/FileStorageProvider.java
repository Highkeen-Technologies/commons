package com.highkeen.commons.file.storage.processor;

import org.springframework.stereotype.Component;

import com.highkeen.commons.file.storage.processor.config.FileStorageProviderConfig;
import com.highkeen.commons.file.storage.processor.impl.FileSystemStorageImpl;

import lombok.AllArgsConstructor;

/** Creates the {@link FileStorage} selected by {@code com.highkeen.commons.file.storage.provider}. */
@AllArgsConstructor
@Component
public class FileStorageProvider {

	private FileStorageProviderConfig fileStorageProviderConfig;

	public FileStorage getInstance() {
		return switch (fileStorageProviderConfig.getProvider()) {
		case FILESYSTEM -> new FileSystemStorageImpl(fileStorageProviderConfig.getUri());
		};
	}
}
