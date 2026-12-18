package com.highkeen.commons.security.keycloak.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.authorization.client.AuthzClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class KeycloakAutoConfigurationTest {

	private final ApplicationContextRunner runner = new ApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(KeycloakConfiguration.class));

	@Test
	void isRegistered() {
		assertThat(ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader()).getCandidates())
				.contains(KeycloakConfiguration.class.getName());
	}

	@Test
	void inactiveWithoutHost() {
		runner.run(context -> assertThat(context).hasNotFailed().doesNotHaveBean(Keycloak.class)
				.doesNotHaveBean(KeyCloakSettings.class));
	}

	@Test
	void clientsFromSettings() {
		runner.withPropertyValues("com.highkeen.commons.security.keycloak.host=http://127.0.0.1:1",
				"com.highkeen.commons.security.keycloak.realm=highkeen",
				"com.highkeen.commons.security.keycloak.client-id=member-service",
				"com.highkeen.commons.security.keycloak.username=admin",
				"com.highkeen.commons.security.keycloak.password=admin-pass").run(context -> {
					assertThat(context.getBean(KeyCloakSettings.class).getClientId()).isEqualTo("member-service");
					assertThat(context).hasSingleBean(Keycloak.class);
					// prototype, created (and connected) only when injected
					assertThat(context.getBeanFactory().getBeanDefinition("authzClient").isPrototype()).isTrue();
					assertThat(context.getBeanNamesForType(AuthzClient.class)).containsExactly("authzClient");
				});
	}
}
