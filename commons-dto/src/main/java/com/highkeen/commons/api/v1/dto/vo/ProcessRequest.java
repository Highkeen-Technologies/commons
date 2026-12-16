package com.highkeen.commons.api.v1.dto.vo;

import java.util.List;
import java.util.Map;

import com.highkeen.commons.api.v1.dto.constant.ProcessRequestDataSourceType;
import com.highkeen.commons.api.v1.dto.constant.Status;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
@AllArgsConstructor
public class ProcessRequest {
	
	protected String fileName;

	protected String reportFileUri;
	
	protected String uri;

	protected Status status;
	
	protected Long totalRecords;

	protected Long successfullyProcessedRecordCount;

	protected Long unsuccessProcessedRecordCount;

	protected List<ProcessStep> steps;
	
	protected ProcessRequestDataSourceType processRequestDataSourceType;
	
	protected Map<String,Object> params;
	
	
}
