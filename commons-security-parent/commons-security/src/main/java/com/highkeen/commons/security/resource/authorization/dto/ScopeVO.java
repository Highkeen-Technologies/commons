package com.highkeen.commons.security.resource.authorization.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScopeVO {
	String name;
	String displayName;
	List<String> derievedScopes;
}
