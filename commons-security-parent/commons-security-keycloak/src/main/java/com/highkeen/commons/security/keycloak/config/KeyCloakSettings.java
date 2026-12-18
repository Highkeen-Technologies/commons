package com.highkeen.commons.security.keycloak.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@ConfigurationProperties(prefix = "com.highkeen.commons.security.keycloak")
@Getter
@Setter
public class KeyCloakSettings {
    String host;
    String realm;
    String username;
    String password;
    String clientId;
    String clientSecret;
}