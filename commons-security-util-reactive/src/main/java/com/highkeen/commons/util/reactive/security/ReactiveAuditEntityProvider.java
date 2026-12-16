package com.highkeen.commons.util.reactive.security;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import com.highkeen.commons.coreapi.domain.api.model.AuditEntry;
import com.highkeen.commons.reactive.security.UserMetaDataContextHolderReactive;

import reactor.core.publisher.Mono;

public class ReactiveAuditEntityProvider {

	

	public static Mono<AuditEntry> getCurrentAuditEntity() {
		try {
			return UserMetaDataContextHolderReactive.getUserMetaData().map(um -> {
				return AuditEntry.builder().who(um.getUserName()).when(LocalDateTime.now(ZoneOffset.UTC)).belongs("")
						.build();
			}).onErrorReturn(AuditEntry.getDefaultCurrentUser());
		} catch (Exception e) {
			return Mono.just(AuditEntry.getDefaultCurrentUser());
		}

	}

}
