package com.highkeen.commons.dao.rdbms.reactive;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.NoRepositoryBean;

import com.highkeen.commons.dao.rdbms.reactive.entity.AbstractReactiveBaseEntity;

@NoRepositoryBean
public interface AbstractBaseEntityReactiveRepository<T extends AbstractReactiveBaseEntity<ID>,ID> extends R2dbcRepository<T, ID>{
}

