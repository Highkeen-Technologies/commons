package com.highkeen.commons.http.client.reactive.vo;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class ApiRequestWithIdentity {
	private String apiId;
	private ApiConfigurationVO apiConfigurationVO;
	private ApiRequestVO apiRequestVO;
}
