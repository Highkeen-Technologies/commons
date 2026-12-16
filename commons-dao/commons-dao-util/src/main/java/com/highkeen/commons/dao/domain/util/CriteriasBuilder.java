package com.highkeen.commons.dao.domain.util;

import java.util.ArrayList;
import java.util.List;

import com.highkeen.commons.dao.domain.util.Criteria.Operator;

import lombok.Getter;

@Getter
public class CriteriasBuilder {

	private List<Criteria> filterCriterias=new ArrayList<>();
	
	private CriteriasBuilder() {
		super();
	}
	
	
	public CriteriasBuilder add(Operator operator,String key,Object value) {
		filterCriterias.add(Criteria.builder().operator(operator).key(key).value(value).build());
		return this;
	}
	
	public CriteriasBuilder add(Operator operator,String key,Object value,Object value1) {
		filterCriterias.add(Criteria.builder().operator(operator).key(key).value(value).value1(value1).build());
		return this;
	}
	
	public CriteriasBuilder add(Operator operator,String key) {
		return add(operator, key,null);
	}
	
	public static CriteriasBuilder newInstance() {
		return new CriteriasBuilder();
	}

	
	
	
}
