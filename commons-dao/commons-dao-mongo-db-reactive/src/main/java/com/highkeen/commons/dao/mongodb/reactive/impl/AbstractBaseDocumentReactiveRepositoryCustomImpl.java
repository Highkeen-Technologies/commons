package com.highkeen.commons.dao.mongodb.reactive.impl;

import java.lang.reflect.ParameterizedType;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

import com.highkeen.commons.dao.mongodb.domain.AbstractBaseDocument;
import com.highkeen.commons.dao.mongodb.reactive.AbstractBaseDocumentReactiveRepositoryCustom;

import reactor.core.publisher.Mono;

public abstract class AbstractBaseDocumentReactiveRepositoryCustomImpl<T extends AbstractBaseDocument<ID>,ID> implements AbstractBaseDocumentReactiveRepositoryCustom<T, ID> {
	
	@Autowired
	protected ReactiveMongoTemplate mongoTemplate;
	
	protected final Class<T> PERSISTENT_CLASS;
	
	
	
	@SuppressWarnings("unchecked")
	public AbstractBaseDocumentReactiveRepositoryCustomImpl() {
		super();
		this.PERSISTENT_CLASS = (Class<T>) ((ParameterizedType) this.getClass().getGenericSuperclass())
                .getActualTypeArguments()[0];

	}
	
	@Override
	public Mono<Page<T>> findAllPaginated(Pageable pageable) {
		Query query= new Query();
		Mono<Long> count$=mongoTemplate.count(query, this.PERSISTENT_CLASS);
		var pageQuery=new Query().with(pageable);
		return mongoTemplate.find(pageQuery, this.PERSISTENT_CLASS)
		.collectList().zipWith(count$)
		.map(t->{
			PageImpl<T> page = new PageImpl<>(
					t.getT1(),
					pageable, t.getT2());
			return page;
		});
	}
	
}
