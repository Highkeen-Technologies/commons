package com.highkeen.commons.coreapi.config;

import org.axonframework.eventhandling.EventMessage;
import org.axonframework.messaging.InterceptorChain;
import org.axonframework.messaging.MessageHandlerInterceptor;
import org.axonframework.messaging.unitofwork.UnitOfWork;

import lombok.extern.slf4j.Slf4j;
@Slf4j
public class HighkeenEventHandlerInterceptor implements MessageHandlerInterceptor<EventMessage<?>> {

	@Override
	public Object handle(UnitOfWork<? extends EventMessage<?>> unitOfWork, InterceptorChain interceptorChain)
			throws Exception {
		EventMessage<?> event = unitOfWork.getMessage();
		log.info("Event fired {}",event.getPayload());
		return interceptorChain.proceed();
	}
}
