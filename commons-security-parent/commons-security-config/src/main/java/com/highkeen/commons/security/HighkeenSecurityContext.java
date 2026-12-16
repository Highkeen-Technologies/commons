package com.highkeen.commons.security;

import java.util.Map;

public class HighkeenSecurityContext {

	public static enum IdentityType{
		USER,SYSTEM;
	}
	
	private static final ThreadLocal<IdentityType> IDENTITY_THREAD_LOCAL=new InheritableThreadLocal<>();
	
	private static final ThreadLocal<Map<String,Object>> STORE_DATA_THREAD_LOCAL=new InheritableThreadLocal<>();
	
	public static void setCurrentIdentityType(IdentityType identityType) {
		IDENTITY_THREAD_LOCAL.set(identityType);
	}
	public static IdentityType getCurrentIdentityType() {
		return IDENTITY_THREAD_LOCAL.get();
	}
	
	public static void storeData(Map<String,Object> o) {
		STORE_DATA_THREAD_LOCAL.set(o);
	}
	
	public static Map<String,Object> getStoreData() {
		return STORE_DATA_THREAD_LOCAL.get();
	}
}
