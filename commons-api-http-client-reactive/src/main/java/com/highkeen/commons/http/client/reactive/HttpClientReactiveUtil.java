package com.highkeen.commons.http.client.reactive;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.reactivestreams.Publisher;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClient.RequestBodySpec;
import org.springframework.web.reactive.function.client.WebClient.RequestHeadersSpec;

import com.highkeen.commons.api.exception.handler.reactive.ReactiveApiExceptionHelper;
import com.highkeen.commons.http.client.reactive.constant.ResponseType;
import com.highkeen.commons.http.client.reactive.vo.ApiConfigurationVO;
import com.highkeen.commons.http.client.reactive.vo.PathVariableVO;
import com.highkeen.commons.http.client.reactive.vo.QueryParameterVO;
import com.highkeen.commons.http.client.reactive.vo.ResponseVO;
import com.highkeen.commons.util.validator.DataType;

import io.restassured.path.json.JsonPath;
import lombok.AllArgsConstructor;

/** Executes an API call described by an {@link ApiConfigurationVO}. */
@Component
@AllArgsConstructor
public class HttpClientReactiveUtil {

	private WebClient webClient;

	/**
	 * Calls the configured API.
	 * <ul>
	 * <li>Path variables are URL-encoded; a missing value is an error.</li>
	 * <li>Query parameters with a {@code null} value are left out, unless {@code required}, which is an error.
	 * Collection values become repeated parameters.</li>
	 * <li>{@code payload}, when set, is sent as the JSON body (any method except GET).</li>
	 * </ul>
	 *
	 * @param apiConfigurationVO the call description
	 * @return a {@code Flux} for {@code SIMPLE_COLLECTION}, otherwise a {@code Mono}
	 * @throws IllegalArgumentException when the configuration is incomplete
	 */
	public Publisher<?> execute(ApiConfigurationVO apiConfigurationVO) {
		HttpMethod httpMethod = HttpMethod.valueOf(apiConfigurationVO.getHttpMethod());
		Map<String, Object> pathVariables = pathVariables(apiConfigurationVO);

		RequestBodySpec request = webClient.method(httpMethod).uri(apiConfigurationVO.getUrl(), uriBuilder -> {
			for (QueryParameterVO parameter : Optional.ofNullable(apiConfigurationVO.getQueryParameters())
					.orElse(List.of())) {
				Object value = parameter.getValue();
				if (value == null) {
					if (parameter.isRequired()) {
						throw new IllegalArgumentException(
								"Missing value for required query parameter '" + parameter.getUrlPlaceholder() + "'");
					}
				} else if (value instanceof Collection<?> values) {
					uriBuilder.queryParam(parameter.getUrlPlaceholder(), values);
				} else {
					uriBuilder.queryParam(parameter.getUrlPlaceholder(), value);
				}
			}
			return uriBuilder.build(pathVariables);
		});

		RequestHeadersSpec<?> spec = request;
		if (apiConfigurationVO.getPayload() != null && httpMethod != HttpMethod.GET) {
			spec = request.bodyValue(apiConfigurationVO.getPayload());
		}
		return extractData(apiConfigurationVO, spec);
	}

	private static Map<String, Object> pathVariables(ApiConfigurationVO apiConfigurationVO) {
		Map<String, Object> values = new HashMap<>();
		for (PathVariableVO pathVariable : Optional.ofNullable(apiConfigurationVO.getPathVariables())
				.orElse(List.of())) {
			if (pathVariable.getValue() == null) {
				throw new IllegalArgumentException(
						"Missing value for path variable '" + pathVariable.getUrlPlaceholder() + "'");
			}
			values.put(pathVariable.getUrlPlaceholder(), pathVariable.getValue());
		}
		return values;
	}

	private Publisher<?> extractData(ApiConfigurationVO apiConfigurationVO, RequestHeadersSpec<?> spec) {
		ResponseVO response = apiConfigurationVO.getResponse();
		if (response == null || response.getType() == null) {
			throw new IllegalArgumentException("ApiConfigurationVO.response.type is required");
		}
		var retrieved = spec.retrieve().onStatus(HttpStatusCode::isError, ReactiveApiExceptionHelper::errorDelegator);
		Optional<String> path = Optional.ofNullable(response.getPath()).flatMap(p -> p);

		switch (ResponseType.valueOf(response.getType())) {
		case SIMPLE_COLLECTION:
			return retrieved.bodyToMono(listType(response.getResponseType())).flatMapIterable(list -> list);
		case COMPLEX_COLLECTION:
		case OBJECT:
			if (path.isPresent()) {
				return retrieved.bodyToMono(String.class).map(body -> JsonPath.from(body).get(path.get()));
			}
			return retrieved.bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {
			});
		default:
			throw new IllegalArgumentException("Unsupported response type " + response.getType());
		}
	}

	/** Type of a {@code SIMPLE_COLLECTION} body such as {@code ["GOLD","SILVER"]}. */
	private static ParameterizedTypeReference<? extends List<?>> listType(String responseType) {
		if (responseType == null) {
			return new ParameterizedTypeReference<List<Object>>() {
			};
		}
		return switch (DataType.valueOf(responseType)) {
		case BOOLEAN -> new ParameterizedTypeReference<List<Boolean>>() {
		};
		case STRING -> new ParameterizedTypeReference<List<String>>() {
		};
		case DOUBLE -> new ParameterizedTypeReference<List<Double>>() {
		};
		case LONG -> new ParameterizedTypeReference<List<Long>>() {
		};
		default -> new ParameterizedTypeReference<List<Object>>() {
		};
		};
	}
}
