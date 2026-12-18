package com.highkeen.commons.security.config;

import java.util.Set;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@ConfigurationProperties(prefix = "com.highkeen.commons.security.config")
@Getter
@Setter
public class SecurityConfigProperty {
	private Set<String> ignorePaths;
	private String defaultClientRegistrationId;
	private Set<String> resourceServerClients;
	private SwaggerOpenapi swaggerOpenApiOauthFlow;
}
