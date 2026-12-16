package com.highkeen.commons.api.v1.dto.vo.helper;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.highkeen.commons.api.v1.dto.constant.ProcessRequestStep;
import com.highkeen.commons.api.v1.dto.constant.Status;
import com.highkeen.commons.api.v1.dto.vo.ProcessStep;


public abstract class DefaultProcessStepProvider {

	private static final List<ProcessStep> STEPS;
	
	static {
		STEPS=Stream.of(ProcessRequestStep.values())
				.map(sn-> new ProcessStep(sn, Status.PENDING))
				.collect(Collectors.toList());
	}
	
	
	public static List<ProcessStep> get(){
		return STEPS.stream().map(data-> {
			ProcessStep processStep=new ProcessStep(data.getName(),data.getStatus());
			return processStep;
		}).collect(Collectors.toList());
	}
}