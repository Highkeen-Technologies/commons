package com.highkeen.commons.security.audit;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.highkeen.commons.security.dto.UserMetaData;

/**
 * Audit information carried as message metadata (e.g. Axon command/event metadata).
 * <p>
 * Values are plain strings so they fit Axon 5's {@code Metadata} (a {@code Map<String, String>}) and are
 * stored verbatim by event stores such as OpenDCB. This class has no framework dependency.
 */
public final class AuditMetadata {

	/** User name of the caller ({@code preferred_username}), or {@link #ANONYMOUS}. */
	public static final String WHO = "who";
	/** Organisation code of the caller, if any. */
	public static final String ORG_CODE = "orgCode";
	/** {@link com.highkeen.commons.security.dto.UserType} name of the caller, if any. */
	public static final String USER_TYPE = "userType";

	/** All audit keys, e.g. for configuring correlation-data propagation. */
	public static final List<String> KEYS = List.of(WHO, ORG_CODE, USER_TYPE);

	public static final String ANONYMOUS = "ANONYMOUS";

	private AuditMetadata() {
	}

	/** Audit metadata for the given user; {@code null} fields are omitted. */
	public static Map<String, String> of(UserMetaData user) {
		if (user == null) {
			return anonymous();
		}
		Map<String, String> metadata = new LinkedHashMap<>();
		metadata.put(WHO, isBlank(user.getUserName()) ? ANONYMOUS : user.getUserName());
		if (!isBlank(user.getOrgCode())) {
			metadata.put(ORG_CODE, user.getOrgCode());
		}
		if (user.getUserType() != null) {
			metadata.put(USER_TYPE, user.getUserType().name());
		}
		return Map.copyOf(metadata);
	}

	/** Audit metadata used when no authenticated user is available. */
	public static Map<String, String> anonymous() {
		return Map.of(WHO, ANONYMOUS);
	}

	private static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}
}
