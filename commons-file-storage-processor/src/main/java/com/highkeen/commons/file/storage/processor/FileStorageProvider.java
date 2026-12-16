package com.highkeen.commons.file.storage.processor;

import org.springframework.stereotype.Component;

import com.highkeen.commons.file.storage.processor.cnfg.FileStorageProviderCnfg;
import com.highkeen.commons.file.storage.processor.impl.FileSystemStorageImpl;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Component
public class FileStorageProvider {

	private FileStorageProviderCnfg fileStorageProviderCnfg;

	public FileStorage getInsatnce() {
		switch (fileStorageProviderCnfg.getProvider()) {
		case FILESYSTEM: {
			return new FileSystemStorageImpl(fileStorageProviderCnfg.getUri());
			
		}
		case AMAZONS3:{
			throw new RuntimeException();	
		}
		default:
			throw new IllegalArgumentException("Unexpected value: " + fileStorageProviderCnfg.getProvider());
		}
	}

}
