package com.highkeen.commons.util.reactive.security;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.highkeen.commons.coreapi.config.AuditEntryProvider;
import com.highkeen.commons.coreapi.domain.api.model.AuditEntry;

@Component
public class SecurityDeligationConfigurationReactive {

	@Autowired
	public void registerAuditEntityProvider(Optional<AuditEntryProvider> optional) {
		if(optional.isPresent()) {
			AuditEntry.setAuditEntryProvider(optional.get());
		}
	}
}
