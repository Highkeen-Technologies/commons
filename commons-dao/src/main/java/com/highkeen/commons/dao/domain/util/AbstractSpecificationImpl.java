package com.highkeen.fettle.commons.dao.domain.util;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import org.hibernate.query.criteria.internal.path.PluralAttributePath;
import org.springframework.data.jpa.domain.Specification;

import com.highkeen.fettle.commons.dao.domain.AbstractBaseEntity;


public abstract class AbstractSpecificationImpl<T extends AbstractBaseEntity<ID>,ID> implements Specification<T>{
	
	protected List<Criteria> filterCriterias;
	
	

	public AbstractSpecificationImpl(List<Criteria> filterCriterias) {
		super();
		this.filterCriterias = Optional.ofNullable(filterCriterias).orElse(Collections.emptyList());
	}


	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public Predicate toPredicate(Root<T> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
        
        List<Predicate> filters = filterCriterias.stream()
        .map(c-> buildCriteriaPredicate(c,root,criteriaBuilder))
       .collect(Collectors.toList());

        if(!filters.isEmpty()) {
        	return criteriaBuilder.or(filters.toArray(new Predicate[filters.size()]));
        }else {
        	return criteriaBuilder.conjunction();
        }
        
      
	}

	
	Predicate buildCriteriaPredicate(Criteria criteria,Root<T> root, CriteriaBuilder criteriaBuilder) {
		switch (criteria.getOperator()) {
		case EQ:
				return criteriaBuilder.equal(getPath(root,criteria), criteria.getValue());
		case LIKE:
			return criteriaBuilder.like(criteriaBuilder.lower(getPath(root,criteria)),String.format(CriteriaConstant.LIKE_PRE_POST, criteria.getValue()));
		case IS_NULL:
			return criteriaBuilder.isNull(getPath(root,criteria));
		default:
			throw new IllegalArgumentException("not support yet");
		}
	}
	
	private Path<String> getPath(Root<T> root, Criteria criteria){
		Path<T> path = root;
		Path<String> pathStr = null;
		if(criteria.getKey().contains(".")) {
			String[] attributes = criteria.getKey().split("\\.");
			for(int i = 0; i < attributes.length; i++ ) {
				if(i < attributes.length -1) {
					Path<T> dummyPath = path.get(attributes[i]);
					if(dummyPath instanceof PluralAttributePath && path instanceof Root) {
						path = ((Root)path).join(attributes[i]);	
					}else if (path instanceof Join && dummyPath instanceof PluralAttributePath) {
						path = ((Join)path).join(attributes[i]);	
					}
					else {
						path = dummyPath;
					}
				}else {
					pathStr = path.get(attributes[i]);
				}
			}
			return pathStr;
		}else {
			return path.get(criteria.getKey());
		}
	}


	
	
	

}
