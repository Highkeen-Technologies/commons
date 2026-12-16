package com.highkeen.fettle.commons.dao.domain.util;

import java.util.ArrayList;
import java.util.List;

import com.highkeen.fettle.commons.dao.domain.util.Criteria.Operator;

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
	
	public CriteriasBuilder add(Operator operator,String key) {
		return add(operator, key,null);
	}
	
	public static CriteriasBuilder newInstance() {
		return new CriteriasBuilder();
	}

	
	
	
}
