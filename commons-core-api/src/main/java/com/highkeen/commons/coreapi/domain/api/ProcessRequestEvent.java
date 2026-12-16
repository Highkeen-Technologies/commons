package com.highkeen.commons.coreapi.domain.api;

import java.util.List;
import java.util.Map;

import com.highkeen.commons.coreapi.domain.api.model.AuditEntry;
import com.highkeen.commons.api.v1.dto.constant.ProcessRequestDataSourceType;
import com.highkeen.commons.api.v1.dto.constant.Status;
import com.highkeen.commons.api.v1.dto.vo.ProcessStep;

import lombok.Getter;

@Getter
public class ProcessRequestEvent extends AuditableAbstractEvent{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final String id;
	private final Map<String,Object> params;
	private final String fileName;
	private final String uri;
	private final Status status;
	private final List<ProcessStep> steps;
	private final ProcessRequestDataSourceType processRequestDataSourceType;
	private final String prospectId;
	
	public ProcessRequestEvent(AuditEntry auditEntry, String id, Map<String,Object> params,String fileName,String uri,Status status,List<ProcessStep> steps,ProcessRequestDataSourceType processRequestDataSourceType,String prospectId) {
		super(auditEntry);
		this.id = id;
		this.params=params;
		this.fileName = fileName;
		this.uri = uri;
		this.status = status;
		this.steps = steps;
		this.processRequestDataSourceType = processRequestDataSourceType;
		this.prospectId = prospectId;
	}
	
}
