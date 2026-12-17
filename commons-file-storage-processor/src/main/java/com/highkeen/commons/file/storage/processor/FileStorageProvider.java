package com.highkeen.commons.file.storage.processor;

import org.springframework.stereotype.Component;

import com.highkeen.commons.file.storage.processor.cnfg.FileStorageProviderCnfg;
import com.highkeen.commons.file.storage.processor.impl.FileSystemStorageImpl;

import lombok.AllArgsConstructor;

/** Creates the {@link FileStorage} selected by {@code com.highkeen.commons.file.storage.provider}. */
@AllArgsConstructor
@Component
public class FileStorageProvider {

	private FileStorageProviderCnfg fileStorageProviderCnfg;

	public FileStorage getInsatnce() {
		return switch (fileStorageProviderCnfg.getProvider()) {
		case FILESYSTEM -> new FileSystemStorageImpl(fileStorageProviderCnfg.getUri());
		};
	}
}
