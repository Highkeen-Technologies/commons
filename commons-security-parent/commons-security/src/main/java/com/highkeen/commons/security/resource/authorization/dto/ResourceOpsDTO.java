package com.highkeen.commons.security.resource.authorization.dto;

import java.util.List;

import com.highkeen.commons.api.v1.dto.PairDto;
import com.highkeen.commons.security.resource.authorization.constant.ActionType;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResourceOpsDTO {
	private String resourceId;
	/**
	 * QUERY,REST
	 */
	private String resourceType;
	/**
	 * CREATE,UPDATE
	 */
	private ActionType actionType;
	
	
	/**
	 * <Permission, PairDto[scope , {policy, [associated roles]}]>
	 */
	private List<PairDto<String, List<String>>> permissionRoleMapping;
	private List<PairDto<String, List<String>>> permissionUserMapping;
}
