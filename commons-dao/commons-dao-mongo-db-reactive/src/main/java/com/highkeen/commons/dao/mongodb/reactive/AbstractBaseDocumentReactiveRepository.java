package com.highkeen.commons.dao.mongodb.reactive;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.data.repository.NoRepositoryBean;

import com.highkeen.commons.dao.mongodb.domain.AbstractBaseDocument;

@NoRepositoryBean
public interface AbstractBaseDocumentReactiveRepository<T extends AbstractBaseDocument<ID>,ID> extends ReactiveMongoRepository<T, ID>{
	 
	
}

