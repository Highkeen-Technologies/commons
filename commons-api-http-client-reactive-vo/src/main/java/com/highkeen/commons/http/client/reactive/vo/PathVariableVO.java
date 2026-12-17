package com.highkeen.commons.http.client.reactive.vo;

import java.util.Optional;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Getter
@NoArgsConstructor
@SuperBuilder(toBuilder = true)
public class PathVariableVO {
	private String urlPlaceholder;
	private String alias;
	private Optional<String> info;
	private Object value;
	
	
}
