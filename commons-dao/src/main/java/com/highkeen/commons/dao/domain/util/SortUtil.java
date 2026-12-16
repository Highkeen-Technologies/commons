package com.highkeen.fettle.commons.dao.domain.util;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Order;

public abstract class SortUtil {
	
	public enum SortOrder{
		asc,dsc;
	}
	
	public static  Order buidOrder(String field) {
		
		String[] tokens=field.split(" ");
		String fieldName=tokens[0];
		SortOrder order=tokens.length ==2 ? SortOrder.valueOf(tokens[1]):SortOrder.asc;

		
		return order == SortOrder.asc ? Order.asc(fieldName):Order.desc(fieldName);
	}
	
	
	
	public static Sort buidSort(List<String> fields) {
		return Sort.by(fields.stream()
				.map(SortUtil::buidOrder).collect(Collectors.toList()));
		
	}

}
