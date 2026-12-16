package com.highkeen.commons.http.client.reactive.vo;

import java.util.Optional;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Getter
@NoArgsConstructor
@SuperBuilder
public class QueryParameterVO {
	private String urlPlaceholder;
	private String alias;
	private Optional<String> info;
	private boolean required;
	private Object value;
	
	public static QueryParameterVOBuilder<?, ?> copy(QueryParameterVO queryParameterVO) {
		QueryParameterVOBuilder<?, ?> builder=QueryParameterVO.builder();
		
		builder
		.urlPlaceholder(queryParameterVO.getUrlPlaceholder())
		.alias(queryParameterVO.getAlias())
		.info(queryParameterVO.getInfo())
		.required(queryParameterVO.isRequired());
	
		return builder;
	}
}
