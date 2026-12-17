package com.highkeen.commons.file.storage.processor;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import org.springframework.core.io.buffer.DataBuffer;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface FileStorage {

	void write(String directoryName, String fileName, InputStream is);

	Flux<DataBuffer> read(String directoryName,String fileName);

	InputStream readAsInputStream(String directoryName,String fileName);

	Mono<Void> create(String path);
	
	OutputStream  createOutputStream(String directoryName,String path) throws IOException ;

}
