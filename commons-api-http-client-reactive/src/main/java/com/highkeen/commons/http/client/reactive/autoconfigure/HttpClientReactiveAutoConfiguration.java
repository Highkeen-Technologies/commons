package com.highkeen.commons.http.client.reactive.autoconfigure;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

import com.highkeen.commons.http.client.reactive.APIResponseAggregator;
import com.highkeen.commons.http.client.reactive.HttpClientReactiveUtil;

/**
 * Provides {@link HttpClientReactiveUtil} and {@link APIResponseAggregator}. The client uses the application's
 * {@code WebClient} bean when there is exactly one (with {@code commons-security-reactive-api-client} that is the
 * load-balanced client that forwards tokens); otherwise it builds one from the {@code WebClient.Builder} bean, or from
 * {@code WebClient.builder()}.
 */
@AutoConfiguration(afterName = "com.highkeen.commons.reactive.client.config.WebClientConfiguration")
@ConditionalOnClass(WebClient.class)
public class HttpClientReactiveAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean
	HttpClientReactiveUtil httpClientReactiveUtil(ObjectProvider<WebClient> webClient,
			ObjectProvider<WebClient.Builder> builder) {
		return new HttpClientReactiveUtil(
				webClient.getIfUnique(() -> builder.getIfUnique(WebClient::builder).build()));
	}

	@Bean
	@ConditionalOnMissingBean
	APIResponseAggregator apiResponseAggregator(HttpClientReactiveUtil httpClientReactiveUtil) {
		return new APIResponseAggregator(httpClientReactiveUtil);
	}
}
