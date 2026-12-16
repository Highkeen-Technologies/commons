package com.highkeen.commons.api.v1.dto.vo;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonSubTypes.Type;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
		  use = JsonTypeInfo.Id.NAME, 
		  include = JsonTypeInfo.As.PROPERTY, 
		  property = "type")
@JsonSubTypes({ 
	  @Type(value = DumpProcessStepResponse.class, name = "DP"),
	  @Type(value = ValidateProcessStepResponse.class, name = "VP"),
	  @Type(value = ReportProcessStepResponse.class, name = "RP"),
	})
public class ProcessStepResponse {
	
}
