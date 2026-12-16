package com.highkeen.commons.coreapi.config;

import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.CommandMessage;
import org.axonframework.messaging.InterceptorChain;
import org.axonframework.messaging.MessageHandlerInterceptor;
import org.axonframework.messaging.unitofwork.UnitOfWork;
import org.axonframework.spring.config.AxonConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.stereotype.Component;


@Component
@ConditionalOnClass(AxonConfiguration.class)
public class CommonMessageHandlerWrapperInterceptor implements MessageHandlerInterceptor<CommandMessage<?>>{

	@Override
	public Object handle(UnitOfWork<? extends CommandMessage<?>> unitOfWork, InterceptorChain interceptorChain)
			throws Exception {
		try {
			return interceptorChain.proceed();
		} catch (Exception e) {
			throw new CommandExecutionException("", e,e);
		}
	}

	

}
