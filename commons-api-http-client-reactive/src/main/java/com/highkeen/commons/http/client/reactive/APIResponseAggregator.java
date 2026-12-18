package com.highkeen.commons.http.client.reactive;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.highkeen.commons.http.client.reactive.vo.ApiConfigurationVO;
import com.highkeen.commons.http.client.reactive.vo.ApiRequestVO;
import com.highkeen.commons.http.client.reactive.vo.ApiRequestWithIdentity;
import com.highkeen.commons.http.client.reactive.vo.PathVariableVO;
import com.highkeen.commons.http.client.reactive.vo.QueryParameterVO;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;

/** Calls several configured APIs in parallel and collects the results by API id. */
public class APIResponseAggregator {

	private final HttpClientReactiveUtil httpClientReactiveUtil;

	public APIResponseAggregator(HttpClientReactiveUtil httpClientReactiveUtil) {
		this.httpClientReactiveUtil = httpClientReactiveUtil;
	}
	
	@SuppressWarnings("unchecked")
	public Mono<Map<String, Object>> getResponse(List<ApiRequestWithIdentity> apiRequestWithIdentities){
		
		return Flux.fromIterable(apiRequestWithIdentities)
		.flatMap(arwi->{
			ApiConfigurationVO apiConfigurationVO = populate(arwi.getApiRequestVO(), arwi.getApiConfigurationVO());
			var result$=httpClientReactiveUtil.execute(apiConfigurationVO);
			var temp=Mono.just(arwi.getApiId());
			
			if(result$ instanceof Mono<?>) {
				return temp.zipWith((Mono<Object>)result$);
			}
			else {
				return temp.zipWith(((Flux<Object>)result$).collectList());
			}
		}).collectMap(Tuple2::getT1,Tuple2::getT2);
		
		
	}
	
	
	/** Copies the template and fills in this request's values. {@code null} lists and maps count as empty. */
	private ApiConfigurationVO populate(ApiRequestVO apiRequestVO, ApiConfigurationVO apiConfigurationVO) {
		Map<String, Object> pathVariables = Optional.ofNullable(apiRequestVO)
				.map(ApiRequestVO::getPathVariables).orElse(Map.of());
		Map<String, List<Object>> queryParameters = Optional.ofNullable(apiRequestVO)
				.map(ApiRequestVO::getQueryParameters).orElse(Map.of());

		return apiConfigurationVO.toBuilder()
				.pathVariables(Optional.ofNullable(apiConfigurationVO.getPathVariables()).orElse(List.of()).stream()
						.<PathVariableVO>map(pathVariableVO -> pathVariableVO.toBuilder()
								.value(pathVariables.get(pathVariableVO.getUrlPlaceholder())).build())
						.toList())
				.queryParameters(Optional.ofNullable(apiConfigurationVO.getQueryParameters()).orElse(List.of())
						.stream()
						.<QueryParameterVO>map(queryParameterVO -> queryParameterVO.toBuilder()
								.value(queryParameters.get(queryParameterVO.getUrlPlaceholder())).build())
						.toList())
				.build();
	}
	
}
