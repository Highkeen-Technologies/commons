package com.highkeen.commons.file.storage.processor;

import java.util.Map;

import reactor.core.publisher.Flux;

public interface FileParser {

	Flux<Map<String,Object>> parse();

}
