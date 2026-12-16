package com.highkeen.commons.coreapi.domain.api.model;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import com.highkeen.commons.coreapi.config.AuditEntryProvider;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class AuditEntry {

	private String who;
	private String belongs;
	private LocalDateTime when;
	private String orgCode;
	private static AuditEntryProvider auditEntryProvider;

	public static void setAuditEntryProvider(AuditEntryProvider auditEntryProvider) {
		AuditEntry.auditEntryProvider = auditEntryProvider;
	}

	public static AuditEntry getCurrentUser() {

		if (auditEntryProvider != null) {
			return auditEntryProvider.getCurrentEntity();
		}
		return AuditEntry.builder().who("ANONYMOUS").when(LocalDateTime.now(ZoneOffset.UTC)).belongs("")
				.orgCode("NA").build();
	}

	public static AuditEntry getDefaultCurrentUser() {
		return AuditEntry.builder().who("ANONYMOUS").when(LocalDateTime.now(ZoneOffset.UTC)).belongs("")
				.orgCode("NA").build();
	}
}
