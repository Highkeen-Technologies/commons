package com.highkeen.commons.api.v1.dto.vo;

import com.highkeen.commons.api.v1.dto.constant.ProcessRequestStep;
import com.highkeen.commons.api.v1.dto.constant.Status;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Setter
public class ProcessStep {
	private ProcessRequestStep name;
	private Status status;
	
	public static ProcessStepBuilder copy(ProcessStep processStep) {
		ProcessStepBuilder builder=ProcessStep.builder();
		
		builder
		.name(processStep.getName())
		.status(processStep.getStatus());
	
		return builder;
	}
	
}
