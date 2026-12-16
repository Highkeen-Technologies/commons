package com.highkeen.commons.file.storage.writer;

import reactor.core.publisher.Mono;

public interface FileWriter {
	
	Mono<Void> write();

}
