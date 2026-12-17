package com.highkeen.commons.util;

/**
 * Per-thread audit context for blocking code: the user, process name and language recorded in the audit columns.
 * <p>
 * Usually you don't set it: Axon event handlers get the command sender from {@code commons-security-util}, and in a
 * servlet request the DAO modules read the logged-in user from Spring Security. Set it in code that has neither,
 * such as a batch job, and call {@link #clear()} in a {@code finally} block, because pooled threads are reused.
 * It does not work in reactive code, which can switch threads.
 */
public class AuditUtil {
	private static ThreadLocal<String> currentUserId = new ThreadLocal<String>();
	private static ThreadLocal<String> currentLanguage = new ThreadLocal<String>();
	private static ThreadLocal<String> procName = new ThreadLocal<String>();
	private static ThreadLocal<Object> userActivity = new ThreadLocal<>();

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
		AuditUtil.userActivity.set(userActivity);
	}


	/** Removes every value set on the current thread. */
	public static void clear() {
		currentUserId.remove();
		currentLanguage.remove();
		procName.remove();
		userActivity.remove();
	}
}
