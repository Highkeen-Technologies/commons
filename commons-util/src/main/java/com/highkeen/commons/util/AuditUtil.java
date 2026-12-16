package com.highkeen.commons.util;

import com.highkeen.commons.util.AuditUtil;

public class AuditUtil {
	private static InheritableThreadLocal<String> currentUserId = new InheritableThreadLocal<String>();
	private static InheritableThreadLocal<String> currentLanguage = new InheritableThreadLocal<String>();
	private static InheritableThreadLocal<String> procName = new InheritableThreadLocal<String>();
	private static InheritableThreadLocal<Object> userActivity = new InheritableThreadLocal<>();

	public static String getCurrentUserId() {
		return currentUserId.get();
	}

	public static void setCurrentUserId(String currentUserId) {
		AuditUtil.currentUserId.set(currentUserId);
	}

	public static String getCurrentLanguage() {
		return currentLanguage.get();
	}

	public static void setCurrentLanguage(String currentLanguage) {
		AuditUtil.currentLanguage.set(currentLanguage);
	}

	public static String getProcName() {
		return procName.get();
	}

	public static void setProcName(String procName) {
		AuditUtil.procName.set(procName);
	}
	
	public static Object getUserActivity() {
		return userActivity.get();
	}

	public static void setUserActivity(Object userActivity) {
		AuditUtil.userActivity.set(procName);
	}

}
