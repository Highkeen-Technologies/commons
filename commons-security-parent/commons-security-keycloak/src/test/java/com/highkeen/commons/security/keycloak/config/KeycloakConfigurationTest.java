package com.highkeen.commons.security.keycloak.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.authorization.client.AuthzClient;
import org.keycloak.representations.AccessTokenResponse;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.test.util.ReflectionTestUtils;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/** Runs the admin client and the authz client against a fake Keycloak server on localhost. */
class KeycloakConfigurationTest {

	private static final String REALM = "highkeen";

	private HttpServer server;
	private String baseUrl;
	private final List<String> requests = new CopyOnWriteArrayList<>();
	private final Map<String, String> tokenForms = new ConcurrentHashMap<>();
	private KeycloakConfiguration configuration;

	@BeforeEach
	void startFakeKeycloak() throws IOException {
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
		server.createContext("/", this::handle);
		server.start();

		KeyCloakSettings settings = new KeyCloakSettings();
		settings.setHost(baseUrl);
		settings.setRealm(REALM);
		settings.setClientId("member-service");
		settings.setClientSecret("s3cret");
		settings.setUsername("admin");
		settings.setPassword("admin-pass");
		configuration = new KeycloakConfiguration();
		ReflectionTestUtils.setField(configuration, "keyCloakSettings", settings);
	}

	@AfterEach
	void stop() {
		server.stop(0);
	}

	private void handle(HttpExchange exchange) throws IOException {
		String path = exchange.getRequestURI().getPath();
		String auth = exchange.getRequestHeaders().getFirst("Authorization");
		requests.add(exchange.getRequestMethod() + " " + path + (auth == null ? "" : " [" + auth + "]"));
		try (InputStream in = exchange.getRequestBody()) {
			String body = new String(in.readAllBytes(), StandardCharsets.UTF_8);
			if (path.endsWith("/protocol/openid-connect/token")) {
				tokenForms.put(path, body);
				json(exchange, 200, """
						{"access_token":"admin-token","expires_in":300,"refresh_expires_in":1800,
						 "refresh_token":"refresh","token_type":"bearer"}""");
			} else if (path.equals("/realms/" + REALM + "/.well-known/uma2-configuration")) {
				json(exchange, 200, """
						{"issuer":"%1$s/realms/%2$s",
						 "token_endpoint":"%1$s/realms/%2$s/protocol/openid-connect/token"}"""
						.formatted(baseUrl, REALM));
			} else if (path.equals("/admin/realms/" + REALM + "/users")) {
				json(exchange, 200, """
						[{"id":"u-1","username":"asha","email":"asha@example.com","enabled":true}]""");
			} else {
				json(exchange, 404, "{}");
			}
		}
	}

	private static void json(HttpExchange exchange, int status, String body) throws IOException {
		byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().add("Content-Type", "application/json");
		exchange.sendResponseHeaders(status, bytes.length);
		exchange.getResponseBody().write(bytes);
		exchange.close();
	}

	@Test
	void adminClientLogsInWithPasswordGrantAndCallsTheAdminApi() {
		Keycloak keycloak = configuration.keycloak();
		try {
			List<UserRepresentation> users = keycloak.realm(REALM).users().list();

			assertThat(users).extracting(UserRepresentation::getUsername).containsExactly("asha");
			String form = tokenForms.get("/realms/" + REALM + "/protocol/openid-connect/token");
			assertThat(form).contains("grant_type=password", "username=admin", "password=admin-pass");
			String clientAuth = Base64.getEncoder()
					.encodeToString("member-service:s3cret".getBytes(StandardCharsets.UTF_8));
			assertThat(requests).contains(
					"POST /realms/" + REALM + "/protocol/openid-connect/token [Basic " + clientAuth + "]",
					"GET /admin/realms/" + REALM + "/users [Bearer admin-token]");
		} finally {
			keycloak.close();
		}
	}

	@Test
	void authzClientUsesClientCredentials() {
		AuthzClient authzClient = configuration.authzClient();

		AccessTokenResponse token = authzClient.obtainAccessToken();

		assertThat(token.getToken()).isEqualTo("admin-token");
		String form = tokenForms.get("/realms/" + REALM + "/protocol/openid-connect/token");
		assertThat(form).contains("grant_type=client_credentials");
		assertThat(requests).anyMatch(r -> r.startsWith("POST /realms/" + REALM + "/protocol/openid-connect/token"));
	}

	@Test
	void authzClientIsANewInstancePerInjection() {
		assertThat(configuration.authzClient()).isNotSameAs(configuration.authzClient());
	}
}
