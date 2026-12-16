package com.highkeen.commons.util.security.axon;

import java.util.Map;
import java.util.stream.Collectors;

import org.axonframework.messaging.commandhandling.CommandMessage;
import org.axonframework.messaging.core.MessageDispatchInterceptor;
import org.axonframework.messaging.core.MessageDispatchInterceptorChain;
import org.axonframework.messaging.core.MessageStream;
import org.axonframework.messaging.core.unitofwork.ProcessingContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import com.highkeen.commons.security.UserMetaDataContextHolder;
import com.highkeen.commons.security.audit.AuditMetadata;

import lombok.extern.slf4j.Slf4j;

/**
 * Adds the caller's {@link AuditMetadata} ({@code who}, {@code orgCode}, {@code userType}) to every dispatched
 * command, taken from the servlet {@link SecurityContextHolder}. Keys already present on the command are left
 * untouched, so callers can still set them explicitly (e.g. batch jobs).
 * <p>
 * Events applied while handling the command inherit these keys through the audit
 * {@link org.axonframework.messaging.core.correlation.CorrelationDataProvider} registered by
 * {@link HighkeenAxonAutoConfiguration}.
 */
@Slf4j
public class AuditMetadataCommandDispatchInterceptor implements MessageDispatchInterceptor<CommandMessage> {

	@Override
	public MessageStream<?> interceptOnDispatch(CommandMessage message, ProcessingContext context,
			MessageDispatchInterceptorChain<CommandMessage> chain) {
		Map<String, String> missing = currentAuditMetadata().entrySet().stream()
				.filter(e -> !message.metadata().containsKey(e.getKey()))
				.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
		return chain.proceed(missing.isEmpty() ? message : message.andMetadata(missing), context);
	}

	private Map<String, String> currentAuditMetadata() {
		var authentication = SecurityContextHolder.getContext().getAuthentication();
		if (!(authentication instanceof JwtAuthenticationToken)) {
			return AuditMetadata.anonymous();
		}
		try {
			return AuditMetadata.of(UserMetaDataContextHolder.getUserMetaData());
		} catch (RuntimeException e) {
			log.warn("Could not read user metadata from the security context; dispatching as anonymous", e);
			return AuditMetadata.anonymous();
		}
	}
}
