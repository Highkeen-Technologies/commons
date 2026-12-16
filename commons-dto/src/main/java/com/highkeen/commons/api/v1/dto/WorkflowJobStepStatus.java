package com.highkeen.commons.api.v1.dto;

import java.io.Serializable;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkflowJobStepStatus implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String status;
	private String errorLog;

	public WorkflowJobStepStatus() {
		super();
	}

	public WorkflowJobStepStatus(String status) {
		super();
		this.status = status;
	}

	public WorkflowJobStepStatus(String status, String errorLog) {
		super();
		this.status = status;
		this.errorLog = errorLog;
	}
	
	
	
	

}
