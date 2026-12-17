package com.highkeen.commons.reactive.client.config;

import java.time.Duration;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.codec.json.Jackson2JsonDecoder;
import org.springframework.http.codec.json.Jackson2JsonEncoder;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.ReactiveClientRegistrationRepository;
import org.springframework.security.oauth2.server.resource.web.reactive.function.client.ServerBearerExchangeFilterFunction;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

import com.highkeen.commons.reactive.client.filter.DelegateFilterFunction;
import com.highkeen.commons.security.config.SecurityConfigProperty;
import com.highkeen.commons.security.dto.AccessTokenResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import reactor.core.publisher.Mono;

@ConditionalOnClass(WebClient.class)
@Configuration
public class WebClientConfiguration {

	private static final String B = "Bearer ";
	@Autowired(required = false)
	private SecurityConfigProperty securityConfigProperty;

	@Bean
	@LoadBalanced
	WebClient.Builder builder(ObjectMapper objectMapper) {
		
		  ExchangeStrategies strategies = ExchangeStrategies
		            .builder()
		            .codecs(clientDefaultCodecsConfigurer -> {
		                clientDefaultCodecsConfigurer.defaultCodecs().jackson2JsonEncoder(new Jackson2JsonEncoder(objectMapper, MediaType.APPLICATION_JSON));
		                clientDefaultCodecsConfigurer.defaultCodecs().jackson2JsonDecoder(new Jackson2JsonDecoder(objectMapper, MediaType.APPLICATION_JSON));

		            }).build();

		WebClient.Builder builder = WebClient.builder().exchangeStrategies(strategies);

		return builder;
	}

	@Bean
	WebClient webClient(WebClient.Builder builder,Optional<ClientRegistrationRepository> crr,Optional<ReactiveClientRegistrationRepository> rcrr) {
		
		if(crr.isEmpty() && rcrr.isEmpty()) {
			return webClient(builder);
		}
		else if(crr.isPresent()) {
			return webClient(builder,crr.get());
		}
		else {
			return webClient(builder,rcrr.get());
		}
	}
	
	private WebClient webClient(WebClient.Builder builder) {
		return builder.filter(new ServerBearerExchangeFilterFunction()).build();
	}

	private WebClient webClient(WebClient.Builder builder, ReactiveClientRegistrationRepository clientRegistrations) {
		if (securityConfigProperty == null
				|| StringUtils.isEmpty(securityConfigProperty.getDefaultClientRegistrationId())) {
			throw new IllegalStateException(
					"com.highkeen.commons.security.config.default-client-registration-id is not set");
		}

		return builder.filter(new DelegateFilterFunction(fetchTokenFilterFunction(clientRegistrations),
				new ServerBearerExchangeFilterFunction())).build();
	}

	private WebClient webClient(WebClient.Builder builder, ClientRegistrationRepository clientRegistrations) {
		if (securityConfigProperty == null
				|| StringUtils.isEmpty(securityConfigProperty.getDefaultClientRegistrationId())) {
			throw new IllegalStateException(
					"com.highkeen.commons.security.config.default-client-registration-id is not set");
		}

		return builder.filter(new DelegateFilterFunction(fetchTokenFilterFunction(clientRegistrations),
				new ServerBearerExchangeFilterFunction())).build();
	}

	private ExchangeFilterFunction fetchTokenFilterFunction(ReactiveClientRegistrationRepository clientRegistrations) {
		Mono<AccessTokenResponse> reactiveToken = cachedUntilExpiry(Mono.defer(() -> clientRegistrations
				.findByRegistrationId(securityConfigProperty.getDefaultClientRegistrationId()).flatMap(this::fetchToken)));

		return ExchangeFilterFunction.ofRequestProcessor(processor -> {

			return reactiveToken.map(atr -> ClientRequest.from(processor)
							.header(HttpHeaders.AUTHORIZATION, B + atr.getToken()).build());
		});

	}

	private ExchangeFilterFunction fetchTokenFilterFunction(ClientRegistrationRepository clientRegistrations) {
		Mono<AccessTokenResponse> token = cachedUntilExpiry(Mono.defer(() -> fetchToken(
				clientRegistrations.findByRegistrationId(securityConfigProperty.getDefaultClientRegistrationId()))));

		return ExchangeFilterFunction.ofRequestProcessor(processor -> {

			return token.map(atr -> ClientRequest.from(processor)
							.header(HttpHeaders.AUTHORIZATION, B + atr.getToken()).build());
		});

	}

	/**
	 * Reuses a fetched token until 30 seconds before it expires, instead of requesting one per call. Failures are
	 * not cached.
	 */
	static Mono<AccessTokenResponse> cachedUntilExpiry(Mono<AccessTokenResponse> source) {
		return source.cache(
				token -> Duration.ofSeconds(Math.max(0, token.getExpiresIn() - 30)),
				error -> Duration.ZERO,
				() -> Duration.ZERO);
	}

	private Mono<AccessTokenResponse> fetchToken(ClientRegistration clientRegistration) {
		
		MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
		formData.add("grant_type", clientRegistration.getAuthorizationGrantType().getValue());
		formData.add("client_id", clientRegistration.getClientId());
		formData.add("client_secret", clientRegistration.getClientSecret());
		
		return WebClient.builder().build()
				.post()
				.uri(clientRegistration.getProviderDetails().getTokenUri())
				.contentType(MediaType.APPLICATION_FORM_URLENCODED)
				.body(BodyInserters.fromFormData(formData))
				.retrieve().onStatus(HttpStatusCode::isError, response -> {
					return response.createException();
				}).bodyToMono(AccessTokenResponse.class);
	}

}
