package com.highkeen.commons.util.security;

import java.util.Optional;

import org.axonframework.config.Configurer;
import org.axonframework.queryhandling.QueryBus;
import org.axonframework.queryhandling.SimpleQueryBus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.highkeen.commons.coreapi.config.AuditEntryProvider;
import com.highkeen.commons.coreapi.domain.api.model.AuditEntry;
import com.highkeen.commons.util.security.axon.query.interceptor.AuditEntityRegisterInterceptor;

@Configuration
public class SecurityDeligationConfiguration {
	
	
	@Bean
	QueryBus queryBus() {
		var queryBus= SimpleQueryBus.builder().build();
		return queryBus;
	}

	@Autowired
	public void registerSequrityInterceptor(Configurer configurer,AuditEntityRegisterInterceptor auditEntityRegisterInterceptor) {
		configurer.eventProcessing()
		.registerDefaultHandlerInterceptor((a,b)->auditEntityRegisterInterceptor);
	}
	
	@Autowired
	public void registerAuditEntityProvider(Optional<AuditEntryProvider> optional) {
		if(optional.isPresent()) {
			AuditEntry.setAuditEntryProvider(optional.get());
		}
	}
	
}
