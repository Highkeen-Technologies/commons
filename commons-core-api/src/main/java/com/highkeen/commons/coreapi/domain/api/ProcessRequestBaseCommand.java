package com.highkeen.commons.coreapi.domain.api;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import com.highkeen.commons.coreapi.domain.api.model.AuditEntry;

import lombok.Getter;

@Getter
public class ProcessRequestBaseCommand extends AuditableAbstractCommand{

	@TargetAggregateIdentifier
	private final String id;
	public ProcessRequestBaseCommand(String id,AuditEntry auditEntry) {
		super(auditEntry);
		this.id = id;
	}
	
}
