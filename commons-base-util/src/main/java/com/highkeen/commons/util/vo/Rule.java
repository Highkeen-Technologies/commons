package com.highkeen.commons.util.vo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@AllArgsConstructor
@Builder
public class Rule {

	@NotEmpty(message = "rule cannot be empty")
	@NotNull(message = "rule cannot be null")
	private String rule;
	private String name;
	private int order;
	private String errorCode;
	private String errorMessage;
}
