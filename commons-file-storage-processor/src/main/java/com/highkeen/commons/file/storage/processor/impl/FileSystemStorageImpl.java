package com.highkeen.commons.file.storage.processor.impl;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.buffer.DataBuffer;

import com.highkeen.commons.file.storage.processor.FileStorage;
import com.highkeen.commons.util.business.exception.HighkeenException;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Primary
@AllArgsConstructor
@Getter
public class FileSystemStorageImpl implements FileStorage {

	private String basePath;

	@Override
	public InputStream readAsInputStream(String directoryName,String fileName) {
		InputStream inputStream = null;
		
		
		Path path=StringUtils.isEmpty(directoryName) ? Path.of(getBasePath(),fileName):Path.of(getBasePath(), directoryName,fileName);
		try {
			inputStream = new FileInputStream(new File(path.toString()));
		} catch (FileNotFoundException e) {
			throw new HighkeenException(e);
		}
		return inputStream;
	}

	@Override
	public void write(String directoryName, String fileName, InputStream is) {
		try {
			
			Files.copy(is, StringUtils.isEmpty(directoryName) ?Path.of(getBasePath(), fileName) :  Path.of(getBasePath(), directoryName, fileName), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			throw new HighkeenException(e);
		}

	}

	@Override
	public Mono<Void> create(String path) {
		new File(Path.of(getBasePath(), path).toString()).mkdir();
		return Mono.empty();
	}

	@Override
	public Flux<DataBuffer> read(String directoryName,String fileName) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public OutputStream createOuputStream(String directoryName,String path) throws IOException  {
		FileOutputStream fileOutputStream = new FileOutputStream(StringUtils.isEmpty(directoryName) ?String.join(File.separator,basePath,path):String.join(File.separator,basePath,directoryName,path));
		return fileOutputStream;
	}


}
