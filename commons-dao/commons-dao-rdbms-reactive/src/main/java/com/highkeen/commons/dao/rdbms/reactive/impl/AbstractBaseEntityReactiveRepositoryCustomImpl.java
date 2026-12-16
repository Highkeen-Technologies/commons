package com.highkeen.commons.dao.rdbms.reactive.impl;

import java.lang.reflect.ParameterizedType;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.relational.core.query.Query;

import com.highkeen.commons.dao.rdbms.reactive.AbstractBaseEntityReactiveRepositoryCustom;
import com.highkeen.commons.dao.rdbms.reactive.entity.AbstractReactiveBaseEntity;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public abstract class AbstractBaseEntityReactiveRepositoryCustomImpl<T extends AbstractReactiveBaseEntity<ID>,ID> implements AbstractBaseEntityReactiveRepositoryCustom<T, ID> {
	
	@Autowired
	protected R2dbcEntityTemplate r2dbcEntityTemplate;
	
	protected final Class<T> PERSISTENT_CLASS;
	
	
	
	@SuppressWarnings("unchecked")
	public AbstractBaseEntityReactiveRepositoryCustomImpl() {
		super();
		this.PERSISTENT_CLASS = (Class<T>) ((ParameterizedType) this.getClass().getGenericSuperclass())
                .getActualTypeArguments()[0];

	}
	
	@Override
	public Mono<Page<T>> findAllPaginated(Pageable pageable) {
		return findAllPaginated(pageable, null);
	}
	
	@Override
	public Mono<T> insert(T entity) {
		
		return r2dbcEntityTemplate.insert(PERSISTENT_CLASS).using(entity);
		
	}
	
	@Override
	public Flux<T> findAllByCriteriaWithFluxResponse(Criteria criteria) {
		Objects.requireNonNull(criteria);
		
		Query query= Query.query(criteria);
		return r2dbcEntityTemplate.select(query, PERSISTENT_CLASS);
	}
	
	@Override
	public Mono<Page<T>> findAllPaginated(Pageable pageable, Criteria criteria) {
		Query query= criteria !=null? Query.query(criteria): Query.empty();
		Mono<Long> count$=r2dbcEntityTemplate.count(query, PERSISTENT_CLASS);
		
		var pageQuery=(criteria !=null? Query.query(criteria): Query.empty()).with(pageable);
		return r2dbcEntityTemplate.select(pageQuery, PERSISTENT_CLASS)
		.collectList().zipWith(count$)
		.map(t->{
			PageImpl<T> page = new PageImpl<>(
					t.getT1(),
					pageable, t.getT2());
			return page;
		});
	}
	
	
	@Override
	public Flux<ID> findAllIds(Criteria criteria) {
		Query query= criteria !=null? Query.query(criteria): Query.empty();
		return r2dbcEntityTemplate.select(query, PERSISTENT_CLASS)
				.map(AbstractReactiveBaseEntity::getKey);
	}
	
}
