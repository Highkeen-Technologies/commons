package com.highkeen.commons.dao.elasticsearch;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.highkeen.commons.dao.elasticsearch.domain.AbstractBaseDocument;

import reactor.core.publisher.Mono;

public interface AbstractBaseDocumentRepositoryCustom<T extends AbstractBaseDocument<ID>,ID>  {

	Mono<Page<T>> findAll(Pageable pageable);
	
}
