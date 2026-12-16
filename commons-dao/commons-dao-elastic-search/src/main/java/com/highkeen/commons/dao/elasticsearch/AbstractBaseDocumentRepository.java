package com.highkeen.commons.dao.elasticsearch;

import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.reactive.ReactiveSortingRepository;

import com.highkeen.commons.dao.elasticsearch.domain.AbstractBaseDocument;

import reactor.core.publisher.Mono;

@NoRepositoryBean
public interface AbstractBaseDocumentRepository<T extends AbstractBaseDocument<ID>,ID>  extends ReactiveSortingRepository<T, ID>{
	
	
	Mono<Long> countByActive(Boolean status);
	

}

