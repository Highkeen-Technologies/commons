package com.highkeen.commons.util.security.axon;

import org.axonframework.messaging.core.MessageHandlerInterceptorChain;
import org.axonframework.messaging.core.MessageHandlerInterceptor;
import org.axonframework.messaging.core.MessageStream;
import org.axonframework.messaging.core.unitofwork.ProcessingContext;
import org.axonframework.messaging.eventhandling.EventMessage;

import com.highkeen.commons.security.audit.AuditMetadata;
import com.highkeen.commons.util.AuditUtil;

/**
 * Exposes the event's {@link AuditMetadata#WHO} metadata through {@link AuditUtil#getCurrentUserId()} while the
 * event handler runs, so JPA projections audited by {@code commons-dao-jpa}'s {@code AuditListener} record the
 * user who caused the event rather than the processor thread's user.
 * <p>
 * {@link AuditUtil} is thread-bound: this only covers handler work done synchronously on the processing thread,
 * which is the case for ordinary (blocking) JPA projection handlers.
 */
public class AuditUtilEventHandlerInterceptor implements MessageHandlerInterceptor<EventMessage> {

	@Override
	public MessageStream<?> interceptOnHandle(EventMessage message, ProcessingContext context,
			MessageHandlerInterceptorChain<EventMessage> chain) {
		String who = message.metadata().get(AuditMetadata.WHO);
		if (who == null) {
			return chain.proceed(message, context);
		}
		String previous = AuditUtil.getCurrentUserId();
		AuditUtil.setCurrentUserId(who);
		try {
			return chain.proceed(message, context);
		} finally {
			AuditUtil.setCurrentUserId(previous);
		}
	}
}
