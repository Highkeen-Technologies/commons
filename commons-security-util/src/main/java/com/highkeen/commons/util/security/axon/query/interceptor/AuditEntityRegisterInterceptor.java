package com.highkeen.commons.util.security.axon.query.interceptor;

import org.axonframework.eventhandling.EventMessage;
import org.axonframework.messaging.InterceptorChain;
import org.axonframework.messaging.MessageHandlerInterceptor;
import org.axonframework.messaging.unitofwork.UnitOfWork;
import org.springframework.stereotype.Component;

import com.highkeen.commons.coreapi.domain.api.AuditableAbstractEvent;
import com.highkeen.commons.util.AuditUtil;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class AuditEntityRegisterInterceptor implements MessageHandlerInterceptor<EventMessage<?>>{

	

	@Override
	public Object handle(UnitOfWork<? extends EventMessage<?>> unitOfWork, InterceptorChain interceptorChain)
			throws Exception {
		log.info("AuditEntityRegisterInterceptor");
		
		if(unitOfWork.getMessage().getPayload() instanceof AuditableAbstractEvent event) {
			AuditUtil.setCurrentUserId(event.getAuditEntry().getWho());
		}
		
		
		return interceptorChain.proceed();
	}
}
