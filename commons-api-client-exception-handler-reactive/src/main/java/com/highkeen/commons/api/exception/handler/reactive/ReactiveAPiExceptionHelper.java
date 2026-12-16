package com.highkeen.commons.api.exception.handler.reactive;

import java.util.Map;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.ClientResponse;

import com.highkeen.commons.exception.constant.HttpStatusMap;
import com.highkeen.commons.util.business.exception.HighkeenException;

import reactor.core.publisher.Mono;

public abstract class ReactiveAPiExceptionHelper {
	
    private static final ParameterizedTypeReference<Map<String,Object>> MAP_STRING_OBJECT_TYPE_REFERENCE =
            new ParameterizedTypeReference<>(){};

	public static Mono<Throwable> errorDeligator(ClientResponse clientResponse){
		
			if(clientResponse.statusCode().isError()) {
				return clientResponse.bodyToMono(MAP_STRING_OBJECT_TYPE_REFERENCE).flatMap(map->{
					HighkeenException exception=HttpStatusMap.getExceptionObject(HttpStatus.resolve(clientResponse.statusCode().value()), map.getOrDefault("code", "").toString(),
							map.getOrDefault("message", "").toString());
					return Mono.error(exception);
				});
			}
			else {
				return Mono.empty();
			}
	}
}
