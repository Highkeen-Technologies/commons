package com.highkeen.commons.coreapi.domain.api;

import java.io.Serializable;

import com.highkeen.commons.coreapi.domain.api.model.AuditEntry;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public abstract class AuditableAbstractEvent implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private  AuditEntry auditEntry;
}