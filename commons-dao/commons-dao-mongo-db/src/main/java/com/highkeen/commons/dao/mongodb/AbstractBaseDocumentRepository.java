package com.highkeen.commons.dao.mongodb;

import java.util.Optional;

import org.springframework.data.repository.NoRepositoryBean;

import com.highkeen.commons.dao.mongodb.domain.AbstractBaseDocument;

@NoRepositoryBean
public interface AbstractBaseDocumentRepository<T extends AbstractBaseDocument<ID>,ID>{
	 
	Optional<T> findById(ID id);
	T save(T t);
}

