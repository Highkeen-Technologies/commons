package com.highkeen.commons.http.client.reactive.vo;

import java.util.List;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Getter
@NoArgsConstructor
@SuperBuilder(toBuilder = true)
public class ApiConfigurationVO{
	
	private String url;
	private String alias;
	private List<PathVariableVO> pathVaraibles;
	private List<QueryParameterVO> queryParameters;
	private ResponseVO response;
	@Builder.Default
	private String httpMethod = "GET";
	private Object payload;
	
}
