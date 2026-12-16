package com.highkeen.commons.api.v1.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class QueryParameterDto {
	private String urlPlaceholder;
	private String alias;
	private String info;
	private boolean required;
}
