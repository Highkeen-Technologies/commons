package com.highkeen.commons.reactive.client.filter;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeFunction;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

class DelegateFilterFunctionTest {

	private static ExchangeFilterFunction bearer(String token) {
		return ExchangeFilterFunction.ofRequestProcessor(
				r -> Mono.just(ClientRequest.from(r).header(HttpHeaders.AUTHORIZATION, "Bearer " + token).build()));
	}

	private final DelegateFilterFunction filter = new DelegateFilterFunction(bearer("service"), bearer("user"));
	private final ClientRequest request = ClientRequest.create(HttpMethod.GET, URI.create("http://member-service/x"))
			.build();

	/** Echoes the Authorization header back as the response's only header. */
	private final ExchangeFunction echo = r -> Mono.just(ClientResponse.create(HttpStatus.OK)
			.header("seen", r.headers().getFirst(HttpHeaders.AUTHORIZATION)).build());

	private String authorizationSent(Mono<ClientResponse> response) {
		return response.map(r -> r.headers().asHttpHeaders().getFirst("seen")).block();
	}

	@Test
	void relaysTheUserTokenByDefault() {
		assertThat(authorizationSent(filter.filter(request, echo))).isEqualTo("Bearer user");
	}

	@Test
	void usesTheServiceTokenWhenRunAsSystemEvenOnAnotherThread() {
		Mono<ClientResponse> call = Mono.defer(() -> filter.filter(request, echo))
				.subscribeOn(Schedulers.boundedElastic());
		assertThat(authorizationSent(ReactiveIdentity.asSystem(call))).isEqualTo("Bearer service");
	}
}
