package com.highkeen.commons.reactive.client.filter;

import org.springframework.security.oauth2.server.resource.web.reactive.function.client.ServerBearerExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeFunction;

import com.highkeen.commons.security.HighkeenSecurityContext;
import com.highkeen.commons.security.HighkeenSecurityContext.IdentityType;

import lombok.AllArgsConstructor;
import reactor.core.publisher.Mono;

@AllArgsConstructor
public class DelegeteFilterFunction implements ExchangeFilterFunction {

	
	private ExchangeFilterFunction tokenExchangeFunction;
	private ServerBearerExchangeFilterFunction serverBearerExchangeFilterFunction;
	
	
	@Override
	public Mono<ClientResponse> filter(ClientRequest request, ExchangeFunction next) {
		
		ExchangeFilterFunction function = IdentityType.SYSTEM ==HighkeenSecurityContext.getCurrentIdentityType()?
				tokenExchangeFunction:serverBearerExchangeFilterFunction;
		
		return function.filter(request, next);
		
		
	}

}
