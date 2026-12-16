package com.highkeen.commons.dao.mongodb.reactive;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.highkeen.commons.dao.mongodb.domain.AbstractBaseDocument;

import reactor.core.publisher.Mono;

public interface AbstractBaseDocumentReactiveRepositoryCustom<T extends AbstractBaseDocument<ID>,ID>  {

	Mono<Page<T>> findAllPaginated(Pageable pageable);
	
}
