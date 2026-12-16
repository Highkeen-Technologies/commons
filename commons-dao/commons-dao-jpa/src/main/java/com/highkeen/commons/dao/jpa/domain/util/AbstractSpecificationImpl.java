package com.highkeen.commons.dao.jpa.domain.util;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.hibernate.metamodel.mapping.ordering.ast.PluralAttributePath;
import org.springframework.data.jpa.domain.Specification;

import com.highkeen.commons.dao.domain.util.Criteria;
import com.highkeen.commons.dao.domain.util.Criteria.Operator;
import com.highkeen.commons.dao.domain.util.CriteriaConstant;
import com.highkeen.commons.dao.jpa.domain.AbstractBaseEntity;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaBuilder.In;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;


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

	
	protected Predicate buildCriteriaPredicate(Criteria criteria,Root<T> root, CriteriaBuilder criteriaBuilder) {
		switch (criteria.getOperator()) {
		case EQ:
				return criteriaBuilder.equal(getPath(root,criteria), criteria.getValue());
		case LIKE:
				return criteriaBuilder.like(criteriaBuilder.lower(getPath(root,criteria)),String.format(CriteriaConstant.LIKE_PRE_POST, criteria.getValue().toString().toLowerCase()));
		case IS_NULL:
				return criteriaBuilder.isNull(getPath(root,criteria));
		case IN:
		case NOT_IN:
			In<String> inClause  = criteriaBuilder.in(getPath(root,criteria));
			if(criteria.getValue() instanceof List<?>) {
				List<?> values = (List<?>)criteria.getValue();
				values.stream().map(Object::toString).forEach(inClause::value);
			}
			return criteria.getOperator() == Operator.IN ? inClause : inClause.not();
		case BTWN:
			return criteriaBuilder.between(root.get(criteria.getKey()), (long)criteria.getValue(),(long)criteria.getValue1());
		case GT:
			return criteriaBuilder.gt(root.get(criteria.getKey()), (Number)criteria.getValue());
		case LT:
			return criteriaBuilder.lt(root.get(criteria.getKey()), (Number)criteria.getValue());
		case NOT_NULL:
			return criteriaBuilder.isNotNull(getPath(root,criteria));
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
