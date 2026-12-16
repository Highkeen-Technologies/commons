package com.highkeen.commons.api.v1.dto.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ReportProcessStepResponse extends ProcessStepResponse {
	private boolean generated;
	private String fileName;
}
