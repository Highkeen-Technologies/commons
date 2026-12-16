package com.highkeen.commons.http.client.reactive.vo;

import java.util.List;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Getter
@NoArgsConstructor
@SuperBuilder
public class ApiConfigurationVO{
	
	private String url;
	private String alias;
	private List<PathVariableVO> pathVaraibles;
	private List<QueryParameterVO> queryParameters;
	private ResponseVO response;
	@Builder.Default
	private String httpMethod = "GET";
	private Object payload;
	
	public static ApiConfigurationVOBuilder<?, ?> copy(ApiConfigurationVO apiConfigurationVO) {
		ApiConfigurationVOBuilder<?, ?> builder=ApiConfigurationVO.builder();
		
		builder
		.url(apiConfigurationVO.getUrl())
		.alias(apiConfigurationVO.getAlias())
		.pathVaraibles(apiConfigurationVO.getPathVaraibles())
		.queryParameters(apiConfigurationVO.getQueryParameters())
		.response(apiConfigurationVO.getResponse())
		.payload(apiConfigurationVO.getPayload());
		
		return builder;
	}
}
