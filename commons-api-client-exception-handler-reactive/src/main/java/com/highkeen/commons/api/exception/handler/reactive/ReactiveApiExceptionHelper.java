package com.highkeen.commons.api.exception.handler.reactive;

import java.util.Map;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.ClientResponse;

import com.highkeen.commons.exception.constant.HttpStatusMap;
import com.highkeen.commons.util.business.exception.HighkeenException;

import reactor.core.publisher.Mono;

public abstract class ReactiveApiExceptionHelper {
	
    private static final ParameterizedTypeReference<Map<String,Object>> MAP_STRING_OBJECT_TYPE_REFERENCE =
            new ParameterizedTypeReference<>(){};

	/**
	 * Turns an error response into the matching {@link HighkeenException}, keeping the downstream {@code code} and
	 * {@code message}. Bodies that are empty or not JSON still produce an exception (with empty code/message), so an
	 * error response is never mistaken for success.
	 *
	 * @param clientResponse the response
	 * @return the exception to signal, or empty for a non-error response
	 */
	public static Mono<Throwable> errorDelegator(ClientResponse clientResponse) {
		if (!clientResponse.statusCode().isError()) {
			return Mono.empty();
		}
		HttpStatus resolved = HttpStatus.resolve(clientResponse.statusCode().value());
		HttpStatus status = resolved != null ? resolved
				: clientResponse.statusCode().is5xxServerError() ? HttpStatus.INTERNAL_SERVER_ERROR : HttpStatus.BAD_REQUEST;
		return clientResponse.bodyToMono(MAP_STRING_OBJECT_TYPE_REFERENCE)
				.onErrorResume(e -> Mono.empty())
				.defaultIfEmpty(Map.of())
				.map(body -> HttpStatusMap.getExceptionObject(status,
						String.valueOf(body.getOrDefault("code", "")), String.valueOf(body.getOrDefault("message", ""))));
	}
}
