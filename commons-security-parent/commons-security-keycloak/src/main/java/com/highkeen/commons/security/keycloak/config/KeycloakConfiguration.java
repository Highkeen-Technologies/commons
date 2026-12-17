package com.highkeen.commons.security.keycloak.config;

import java.util.HashMap;
import java.util.Map;

import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.authorization.client.AuthzClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;


@Configuration
public class KeycloakConfiguration {

	@Autowired
    private KeyCloakSettings keyCloakSettings;

    
    
    @Bean
    @Scope("prototype")
	public AuthzClient authzClient() {
		
		Map<String, Object> map=new HashMap<>();
		map.put("secret", keyCloakSettings.getClientSecret());
		
		org.keycloak.authorization.client.Configuration configuration=new org.keycloak.authorization.client.Configuration(keyCloakSettings.getHost(), keyCloakSettings.getRealm(), keyCloakSettings.getClientId(), map, null);
		AuthzClient authzClient = AuthzClient.create(configuration);
		
		//log.info(authzClient.authorization().authorize().getToken());
		return authzClient;
	}
    
    @Bean
    public Keycloak keycloak() {
        return KeycloakBuilder.builder() //
                .serverUrl(keyCloakSettings.getHost()) //
                .realm(keyCloakSettings.getRealm()) //
                .grantType(OAuth2Constants.PASSWORD) //
                .clientId(keyCloakSettings.getClientId()) //
                .clientSecret(keyCloakSettings.getClientSecret()) //
                .username(keyCloakSettings.getUsername()) //
                .password(keyCloakSettings.getPassword()) //
                .build();
    }
    
   
}
