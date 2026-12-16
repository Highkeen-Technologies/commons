package com.highkeen.commons.security.config;

import java.util.Set;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Component
@ConfigurationProperties(prefix = "com.highkeen.commons.security.config")
@Getter
@Setter
public class SecurityConfigProperty {
	private Set<String> ignorePaths;
	private String defaultClientRegistrationId;
	private Set<String> resourceServerClients;
	private SwaggerOpenapi swaggerOpenApiOauthFlow;
}
