package com.highkeen.commons.coreapi.domain.api;

import com.highkeen.commons.coreapi.domain.api.model.AuditEntry;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public abstract class AuditableAbstractCommand{
	private final AuditEntry auditEntry;
	
}