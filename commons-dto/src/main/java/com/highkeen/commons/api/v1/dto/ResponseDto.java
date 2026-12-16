package com.highkeen.commons.api.v1.dto;

import java.util.List;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
@Builder
public class ResponseDto {
	private String type;
	private List<String> properties;
	private String path;
	private String responseType;
}
