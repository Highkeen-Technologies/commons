package com.highkeen.commons.api.v1.dto.vo;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ValidateProcessStepResponse extends ProcessStepResponse {
	private long successRecords;
	private long failedRecords;
	private List<String> processedIds;
}
