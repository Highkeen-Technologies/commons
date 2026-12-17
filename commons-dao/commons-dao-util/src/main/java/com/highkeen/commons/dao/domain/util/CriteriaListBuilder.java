package com.highkeen.commons.dao.domain.util;

import java.util.ArrayList;
import java.util.List;

import com.highkeen.commons.dao.domain.util.Criteria.Operator;

import lombok.Getter;

@Getter
public class CriteriaListBuilder {

	private List<Criteria> filterCriteria=new ArrayList<>();
	
	private CriteriaListBuilder() {
		super();
	}
	
	
	public CriteriaListBuilder add(Operator operator,String key,Object value) {
		filterCriteria.add(Criteria.builder().operator(operator).key(key).value(value).build());
		return this;
	}
	
	public CriteriaListBuilder add(Operator operator,String key,Object value,Object value1) {
		filterCriteria.add(Criteria.builder().operator(operator).key(key).value(value).value1(value1).build());
		return this;
	}
	
	public CriteriaListBuilder add(Operator operator,String key) {
		return add(operator, key,null);
	}
	
	public static CriteriaListBuilder newInstance() {
		return new CriteriaListBuilder();
	}

	
	
	
}
