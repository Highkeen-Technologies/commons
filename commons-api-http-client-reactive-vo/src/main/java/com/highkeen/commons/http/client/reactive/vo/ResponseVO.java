package com.highkeen.commons.http.client.reactive.vo;

import java.util.List;
import java.util.Optional;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Getter
@NoArgsConstructor
@SuperBuilder
public class ResponseVO {
	private String type;
	private List<String> properties;
	private Optional<String> path;
	private String responseType;
}
