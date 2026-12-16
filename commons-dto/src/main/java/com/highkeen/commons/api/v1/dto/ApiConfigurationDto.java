package com.highkeen.commons.api.v1.dto;

import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class ApiConfigurationDto {
	private String url;
	private String alias;
	private List<PathVariableDto> pathVaraibles;
	private List<QueryParameterDto> queryParameters;
	private ResponseDto response;
}
