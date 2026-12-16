package com.highkeen.fettle.commons.dao.domain.util;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class Criteria {

	public static enum Operator{
		EQ,LIKE,NOT_NULL,IS_NULL,GT,LT,GTE,LTE
	} 
	private String key;
	private Object value;
	private Operator operator;
	
}
