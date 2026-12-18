package com.highkeen.commons.security.keycloak.config;

import java.util.HashMap;
import java.util.Map;

import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.authorization.client.AuthzClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Scope;

/**
 * Auto-configuration for the Keycloak admin client and the authorization client, from
 * {@code com.highkeen.commons.security.keycloak.*}. Active only when {@code com.highkeen.commons.security.keycloak.host}
 * is set. Each bean backs off if the application defines its own.
 */
@AutoConfiguration
@EnableConfigurationProperties(KeyCloakSettings.class)
@ConditionalOnProperty(prefix = "com.highkeen.commons.security.keycloak", name = "host")
public class KeycloakConfiguration {

	private final KeyCloakSettings keyCloakSettings;

	public KeycloakConfiguration(KeyCloakSettings keyCloakSettings) {
		this.keyCloakSettings = keyCloakSettings;
	}

	/** Prototype: each injection point gets its own client. */
	@Bean
	@Scope("prototype")
	@ConditionalOnMissingBean
	public AuthzClient authzClient() {
		Map<String, Object> credentials = new HashMap<>();
		credentials.put("secret", keyCloakSettings.getClientSecret());
		org.keycloak.authorization.client.Configuration configuration = new org.keycloak.authorization.client.Configuration(
				keyCloakSettings.getHost(), keyCloakSettings.getRealm(), keyCloakSettings.getClientId(), credentials,
				null);
		return AuthzClient.create(configuration);
	}

	/** Admin client (password grant); closed when the application context shuts down. */
	@Bean
	@ConditionalOnMissingBean
	public Keycloak keycloak() {
		return KeycloakBuilder.builder()
				.serverUrl(keyCloakSettings.getHost())
				.realm(keyCloakSettings.getRealm())
				.grantType(OAuth2Constants.PASSWORD)
				.clientId(keyCloakSettings.getClientId())
				.clientSecret(keyCloakSettings.getClientSecret())
				.username(keyCloakSettings.getUsername())
				.password(keyCloakSettings.getPassword())
				.build();
	}
}
