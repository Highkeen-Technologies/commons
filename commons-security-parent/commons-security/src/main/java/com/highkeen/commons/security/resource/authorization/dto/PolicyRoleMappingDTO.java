package com.highkeen.commons.security.resource.authorization.dto;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PolicyRoleMappingDTO {
	private String policyName;
	private List<String> roles;
}
