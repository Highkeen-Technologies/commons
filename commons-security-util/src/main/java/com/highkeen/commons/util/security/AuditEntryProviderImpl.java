package com.highkeen.commons.util.security;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.springframework.stereotype.Component;

import com.highkeen.commons.coreapi.config.AuditEntryProvider;
import com.highkeen.commons.coreapi.domain.api.model.AuditEntry;
import com.highkeen.commons.security.UserMetaDataContextHolder;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class AuditEntryProviderImpl implements AuditEntryProvider {

	@Override
	public AuditEntry getCurrentEntity() {
		var builder = AuditEntry.builder();
		builder.when(LocalDateTime.now(ZoneOffset.UTC)).belongs("");
		try {
			var um = UserMetaDataContextHolder.getUserMetaData();
			builder.who(um.getUserName())
			.orgCode("ORG-321");
		} catch (Exception e) {
			builder.who("ANONYMOUS");
			log.error("error", e);

		}
		return builder.build();
	}

}
