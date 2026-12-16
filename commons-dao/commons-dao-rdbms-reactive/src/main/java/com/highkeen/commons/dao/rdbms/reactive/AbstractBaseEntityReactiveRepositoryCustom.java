package com.highkeen.commons.dao.rdbms.reactive;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.relational.core.query.Criteria;

import com.highkeen.commons.dao.rdbms.reactive.entity.AbstractReactiveBaseEntity;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface AbstractBaseEntityReactiveRepositoryCustom<T extends AbstractReactiveBaseEntity<ID>,ID>  {

	Mono<Page<T>> findAllPaginated(Pageable pageable);
	Mono<Page<T>> findAllPaginated(Pageable pageable,Criteria criteria);
	Mono<T> insert(T entity);
	
	Flux<T> findAllByCriteriaWithFluxResponse(Criteria criteria);
	Flux<ID> findAllIds(Criteria criteria);
	
}
