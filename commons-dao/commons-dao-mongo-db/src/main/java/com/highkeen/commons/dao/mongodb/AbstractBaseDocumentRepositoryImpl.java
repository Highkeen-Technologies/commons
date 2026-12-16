package com.highkeen.commons.dao.mongodb;

import java.lang.reflect.ParameterizedType;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;

import com.highkeen.commons.dao.mongodb.domain.AbstractBaseDocument;

public abstract class AbstractBaseDocumentRepositoryImpl<T extends AbstractBaseDocument<ID>,ID> implements AbstractBaseDocumentRepository<T, ID> {
	
	@Autowired
	protected MongoTemplate mongoTemplate;
	
	protected final Class<T> PERSISTENT_CLASS;
	
	
	
	@SuppressWarnings("unchecked")
	public AbstractBaseDocumentRepositoryImpl() {
		super();
		this.PERSISTENT_CLASS = (Class<T>) ((ParameterizedType) this.getClass().getGenericSuperclass())
                .getActualTypeArguments()[0];

	}
	@Override
	public Optional<T> findById(ID id) {
		return Optional.ofNullable(mongoTemplate.findById(id, PERSISTENT_CLASS));
	}
	@Override
	public T save(T t) {
		return mongoTemplate.save(t);
	}
}
