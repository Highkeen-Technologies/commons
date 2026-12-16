package com.highkeen.commons.coreapi.config;

import com.highkeen.commons.coreapi.domain.api.model.AuditEntry;

public interface AuditEntryProvider {

	AuditEntry getCurrentEntity();
}
