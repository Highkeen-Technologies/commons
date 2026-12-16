package com.highkeen.commons.http.client.reactive;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.highkeen.commons.http.client.reactive.vo.ApiConfigurationVO;
import com.highkeen.commons.http.client.reactive.vo.ApiRequestVO;
import com.highkeen.commons.http.client.reactive.vo.ApiRequestWithIdentity;
import com.highkeen.commons.http.client.reactive.vo.PathVariableVO;
import com.highkeen.commons.http.client.reactive.vo.QueryParameterVO;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;

@Component
public class APIResponseAggregator {

	@Autowired
	private HttpClientReactiveUtil httpClientReactiveUtil;
	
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
	
	
	private ApiConfigurationVO populate(ApiRequestVO apiRequestVO,ApiConfigurationVO apiConfigurationVO) {
		Map<String,Object> pathVariables = apiRequestVO.getPathVaraibles();
		Map<String,List<Object>> queryParameters = apiRequestVO.getQueryParameters();
		
		return ApiConfigurationVO.copy(apiConfigurationVO)
		.pathVaraibles(apiConfigurationVO.getPathVaraibles().stream().map(pathVariableVO -> 
		PathVariableVO.copy(pathVariableVO).value(pathVariables.get(pathVariableVO.getUrlPlaceholder())).build()
				).collect(Collectors.toList()))
		.queryParameters(apiConfigurationVO.getQueryParameters().stream().map(queryParameterVO -> 
		QueryParameterVO.copy(queryParameterVO).value(queryParameters.get(queryParameterVO.getUrlPlaceholder())).build()
				).collect(Collectors.toList()))
		.build();
	}
	
}
