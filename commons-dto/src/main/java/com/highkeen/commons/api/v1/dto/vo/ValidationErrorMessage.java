package com.highkeen.commons.api.v1.dto.vo;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class ValidationErrorMessage {
	private String code;
	private String desc;
}
