package com.highkeen.commons.security.config;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SwaggerOpenapi {
	private String authorizationUrl;
	private String tokenUrl;
}
