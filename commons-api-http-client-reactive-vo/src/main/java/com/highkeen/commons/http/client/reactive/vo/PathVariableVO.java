package com.highkeen.commons.http.client.reactive.vo;

import java.util.Optional;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Getter
@NoArgsConstructor
@SuperBuilder
public class PathVariableVO {
	private String urlPlaceholder;
	private String alias;
	private Optional<String> info;
	private Object value;
	
	
	public static PathVariableVOBuilder<?, ?> copy(PathVariableVO pathVariableVO) {
		PathVariableVOBuilder<?, ?> builder=PathVariableVO.builder();
		
		builder
		.urlPlaceholder(pathVariableVO.getUrlPlaceholder())
		.alias(pathVariableVO.getAlias())
		.info(pathVariableVO.getInfo());
	
		return builder;
	}
}
