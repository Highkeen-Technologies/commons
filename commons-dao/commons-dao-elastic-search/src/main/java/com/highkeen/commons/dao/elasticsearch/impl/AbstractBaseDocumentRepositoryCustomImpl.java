package com.highkeen.commons.dao.elasticsearch.impl;

import java.lang.reflect.ParameterizedType;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.ReactiveElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;

import com.highkeen.commons.dao.elasticsearch.AbstractBaseDocumentRepositoryCustom;
import com.highkeen.commons.dao.elasticsearch.domain.AbstractBaseDocument;

import reactor.core.publisher.Mono;

public abstract class AbstractBaseDocumentRepositoryCustomImpl<T extends AbstractBaseDocument<ID>, ID> implements AbstractBaseDocumentRepositoryCustom<T, ID>{

	protected final Class<T> PERSISTENT_CLASS;
	
	
	
	@SuppressWarnings("unchecked")
	public AbstractBaseDocumentRepositoryCustomImpl() {
		super();
		 this.PERSISTENT_CLASS = (Class<T>) ((ParameterizedType) this.getClass().getGenericSuperclass())
	                .getActualTypeArguments()[0];
	}

	@Autowired
	protected ReactiveElasticsearchOperations operations;
	
	@Override
	public Mono<Page<T>> findAll(Pageable pageable) {
		Query query=Query.findAll();
		Mono<Long> count$=operations.count(query, this.PERSISTENT_CLASS);
		
		return operations.search(Query.findAll().setPageable(pageable), this.PERSISTENT_CLASS)
		.collectList().zipWith(count$)
		.map(t->{
			PageImpl<T> page = new PageImpl<>(
					t.getT1().stream().map(SearchHit::getContent).collect(Collectors.toList()),
					pageable, t.getT2());
			return page;
		});
		
		
		
	}
}
