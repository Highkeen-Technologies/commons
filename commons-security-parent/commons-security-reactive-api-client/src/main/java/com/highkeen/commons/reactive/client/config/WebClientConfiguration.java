package com.highkeen.commons.reactive.client.config;

import java.time.Duration;
import java.util.Optional;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Scope;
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

/**
 * Auto-configuration for a load-balanced {@code WebClient} that forwards tokens: with a (reactive)
 * {@code ClientRegistrationRepository} it sends a cached client-credentials token for
 * {@code com.highkeen.commons.security.config.default-client-registration-id} when there is no user token, otherwise
 * it relays the current user's JWT. Runs before Spring Boot's {@code WebClientAutoConfiguration}, so its
 * {@code WebClient.Builder} (load-balanced, using the application's Jackson 2 {@code ObjectMapper}) is the one
 * injected. Each bean backs off if the application defines its own.
 */
@AutoConfiguration(beforeName = "org.springframework.boot.webclient.autoconfigure.WebClientAutoConfiguration", afterName = {
		"org.springframework.boot.jackson2.autoconfigure.Jackson2AutoConfiguration",
		"org.springframework.boot.security.oauth2.client.autoconfigure.OAuth2ClientAutoConfiguration",
		"org.springframework.boot.security.oauth2.client.autoconfigure.reactive.ReactiveOAuth2ClientAutoConfiguration" })
@ConditionalOnClass(WebClient.class)
public class WebClientConfiguration {

	private static final String B = "Bearer ";

	private final SecurityConfigProperty securityConfigProperty;

	public WebClientConfiguration(ObjectProvider<SecurityConfigProperty> securityConfigProperty) {
		this.securityConfigProperty = securityConfigProperty.getIfAvailable();
	}

	/** Prototype, like Spring Boot's: a builder is mutable, so each injection point gets its own. */
	@Bean
	@LoadBalanced
	@Scope("prototype")
	@ConditionalOnMissingBean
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
	@ConditionalOnMissingBean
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
