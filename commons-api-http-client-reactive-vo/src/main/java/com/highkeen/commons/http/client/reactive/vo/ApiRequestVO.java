package com.highkeen.commons.http.client.reactive.vo;

import java.util.List;
import java.util.Map;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Getter
@NoArgsConstructor
@SuperBuilder
public class ApiRequestVO{
	
	private String apiId;
	private Map<String, List<Object>> queryParameters;
	private Map<String,Object> pathVariables;
}
