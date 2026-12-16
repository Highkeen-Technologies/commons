package com.highkeen.commons.security.keycloak.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Component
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