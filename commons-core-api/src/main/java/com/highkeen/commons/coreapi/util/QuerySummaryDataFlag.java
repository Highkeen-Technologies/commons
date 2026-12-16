package com.highkeen.commons.coreapi.util;

public abstract class QuerySummaryDataFlag {
	private static final ThreadLocal<Boolean> THREAD_LOCAL=new InheritableThreadLocal<>();
	//private static final ThreadLocal<Boolean> THREAD_LOCAL=new ThreadLocal<>();
	
	
	public static void setValue(Boolean value) {
		THREAD_LOCAL.set(value);
	}
	
	
	public static Boolean getValue() {
		return THREAD_LOCAL.get();
	}
}
