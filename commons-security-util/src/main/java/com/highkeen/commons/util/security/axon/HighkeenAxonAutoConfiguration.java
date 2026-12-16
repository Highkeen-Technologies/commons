package com.highkeen.commons.util.security.axon;

import org.axonframework.messaging.commandhandling.CommandMessage;
import org.axonframework.messaging.core.MessageDispatchInterceptor;
import org.axonframework.messaging.core.MessageHandlerInterceptor;
import org.axonframework.messaging.core.correlation.CorrelationDataProvider;
import org.axonframework.messaging.core.correlation.SimpleCorrelationDataProvider;
import org.axonframework.messaging.eventhandling.EventMessage;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import com.highkeen.commons.security.audit.AuditMetadata;

/**
 * Axon 5 wiring for Spring MVC (servlet) services. Axon's Spring Boot support registers interceptor and
 * correlation-data-provider beans automatically.
 * <ul>
 * <li>Commands get the caller's audit metadata ({@link AuditMetadataCommandDispatchInterceptor}).</li>
 * <li>Events inherit it from the command that caused them ({@code auditCorrelationDataProvider}).</li>
 * <li>Event handlers see it through {@code AuditUtil} ({@link AuditUtilEventHandlerInterceptor}).</li>
 * </ul>
 * Command validation is set up by {@link HighkeenAxonValidationAutoConfiguration}. Event storage, token storage
 * and sagas are intentionally not configured here (see OpenDCB).
 */
@AutoConfiguration
@ConditionalOnClass({ CommandMessage.class, org.springframework.security.core.context.SecurityContextHolder.class })
public class HighkeenAxonAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean(name = "auditCorrelationDataProvider")
	CorrelationDataProvider auditCorrelationDataProvider() {
		return new SimpleCorrelationDataProvider(AuditMetadata.KEYS.toArray(String[]::new));
	}

	@Bean
	@ConditionalOnMissingBean(AuditMetadataCommandDispatchInterceptor.class)
	MessageDispatchInterceptor<CommandMessage> auditMetadataCommandDispatchInterceptor() {
		return new AuditMetadataCommandDispatchInterceptor();
	}

	@Bean
	@ConditionalOnMissingBean(AuditUtilEventHandlerInterceptor.class)
	MessageHandlerInterceptor<EventMessage> auditUtilEventHandlerInterceptor() {
		return new AuditUtilEventHandlerInterceptor();
	}
}
