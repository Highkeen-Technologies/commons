package com.highkeen.commons.reactive.client.filter;

import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeFunction;

import com.highkeen.commons.security.HighkeenSecurityContext.IdentityType;

import lombok.AllArgsConstructor;
import reactor.core.publisher.Mono;

/**
 * Sends the service-account token when the call runs with {@link IdentityType#SYSTEM} (see
 * {@link ReactiveIdentity#asSystem(Mono)}), otherwise relays the caller's bearer token.
 */
@AllArgsConstructor
public class DelegeteFilterFunction implements ExchangeFilterFunction {

	private ExchangeFilterFunction tokenExchangeFunction;
	private ExchangeFilterFunction serverBearerExchangeFilterFunction;

	@Override
	public Mono<ClientResponse> filter(ClientRequest request, ExchangeFunction next) {
		return Mono.deferContextual(context -> {
			ExchangeFilterFunction function = ReactiveIdentity.current(context) == IdentityType.SYSTEM
					? tokenExchangeFunction
					: serverBearerExchangeFilterFunction;
			return function.filter(request, next);
		});
	}
}
