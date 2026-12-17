package com.highkeen.commons.http.client.reactive;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import com.highkeen.commons.http.client.reactive.vo.ApiConfigurationVO;
import com.highkeen.commons.http.client.reactive.vo.ApiRequestVO;
import com.highkeen.commons.http.client.reactive.vo.ApiRequestWithIdentity;
import com.highkeen.commons.http.client.reactive.vo.PathVariableVO;
import com.highkeen.commons.http.client.reactive.vo.QueryParameterVO;
import com.highkeen.commons.http.client.reactive.vo.ResponseVO;
import com.highkeen.commons.util.business.exception.HighkeenDataNotFoundException;
import com.highkeen.commons.util.business.exception.HighkeenInternalErrorException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Runs the client against a real local HTTP server. */
class HttpClientReactiveUtilTest {

	record Received(String method, String uri, String body) {
	}

	HttpServer server;
	String baseUrl;
	final List<Received> received = new CopyOnWriteArrayList<>();
	HttpClientReactiveUtil client;

	@BeforeEach
	void start() throws IOException {
		server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
		server.createContext("/", this::handle);
		server.start();
		baseUrl = "http://localhost:" + server.getAddress().getPort();
		client = new HttpClientReactiveUtil(WebClient.create());
	}

	@AfterEach
	void stop() {
		server.stop(0);
	}

	private void handle(HttpExchange exchange) throws IOException {
		String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
		String uri = exchange.getRequestURI().getRawPath()
				+ (exchange.getRequestURI().getRawQuery() == null ? "" : "?" + exchange.getRequestURI().getRawQuery());
		received.add(new Received(exchange.getRequestMethod(), uri, body));
		String path = exchange.getRequestURI().getPath();
		int status = 200;
		String response;
		if (path.startsWith("/missing")) {
			status = 404;
			response = "{\"code\":\"ERR-01\",\"message\":\"Plan not found\"}";
		} else if (path.startsWith("/broken")) {
			status = 500;
			response = "";
		} else if (path.startsWith("/codes")) {
			response = "[\"GOLD\",\"SILVER\"]";
		} else {
			response = "{\"content\":[{\"code\":\"GOLD\"},{\"code\":\"SILVER\"}],\"total\":2}";
		}
		byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().add("Content-Type", "application/json");
		exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
		if (bytes.length > 0) {
			exchange.getResponseBody().write(bytes);
		}
		exchange.close();
	}

	private static ResponseVO object(String path) {
		return ResponseVO.builder().type("OBJECT").path(Optional.ofNullable(path)).build();
	}

	@Test
	void sendsPayloadWithConfiguredMethod() {
		var config = ApiConfigurationVO.builder().url(baseUrl + "/plans").httpMethod("POST")
				.payload(Map.of("name", "Gold")).response(object(null)).build();

		Object result = ((Mono<?>) client.execute(config)).block();

		assertThat(received).singleElement().satisfies(r -> {
			assertThat(r.method()).isEqualTo("POST");
			assertThat(r.body()).isEqualTo("{\"name\":\"Gold\"}");
		});
		assertThat(result).isInstanceOf(Map.class);
	}

	@Test
	void encodesPathVariablesAndSkipsNullOptionalQueryParameters() {
		var config = ApiConfigurationVO.builder().url(baseUrl + "/plans/type/{type}")
				.pathVaraibles(List.of(PathVariableVO.builder().urlPlaceholder("type").value("A&B 1").build()))
				.queryParameters(List.of(
						QueryParameterVO.builder().urlPlaceholder("status").value(List.of("ACTIVE", "DRAFT")).build(),
						QueryParameterVO.builder().urlPlaceholder("size").build()))
				.response(object("content.code")).build();

		Object result = ((Mono<?>) client.execute(config)).block();

		assertThat(received.get(0).uri()).isEqualTo("/plans/type/A%26B%201?status=ACTIVE&status=DRAFT");
		assertThat(result).isEqualTo(List.of("GOLD", "SILVER"));
	}

	@Test
	void missingValuesAreClearErrors() {
		var pathConfig = ApiConfigurationVO.builder().url(baseUrl + "/plans/{id}")
				.pathVaraibles(List.of(PathVariableVO.builder().urlPlaceholder("id").build())).response(object(null))
				.build();
		assertThatThrownBy(() -> client.execute(pathConfig)).isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("path variable 'id'");

		var queryConfig = ApiConfigurationVO.builder().url(baseUrl + "/plans")
				.queryParameters(List.of(QueryParameterVO.builder().urlPlaceholder("org").required(true).build()))
				.response(object(null)).build();
		assertThatThrownBy(() -> client.execute(queryConfig)).isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("query parameter 'org'");
	}

	@Test
	void simpleCollectionDecodesElements() {
		var config = ApiConfigurationVO.builder().url(baseUrl + "/codes")
				.response(ResponseVO.builder().type("SIMPLE_COLLECTION").responseType("STRING").build()).build();

		assertThat(((Flux<?>) client.execute(config)).collectList().block()).isEqualTo(List.of("GOLD", "SILVER"));
	}

	@Test
	void errorResponsesBecomeHighkeenExceptions() {
		var notFound = ApiConfigurationVO.builder().url(baseUrl + "/missing")
				.response(ResponseVO.builder().type("SIMPLE_COLLECTION").responseType("STRING").build()).build();
		assertThatThrownBy(() -> ((Flux<?>) client.execute(notFound)).collectList().block())
				.isInstanceOf(HighkeenDataNotFoundException.class).hasMessage("Plan not found");

		var broken = ApiConfigurationVO.builder().url(baseUrl + "/broken").response(object(null)).build();
		assertThatThrownBy(() -> ((Mono<?>) client.execute(broken)).block())
				.isInstanceOf(HighkeenInternalErrorException.class);
	}

	@Test
	void aggregatorToleratesNullListsAndMaps() throws Exception {
		APIResponseAggregator aggregator = new APIResponseAggregator();
		var field = APIResponseAggregator.class.getDeclaredField("httpClientReactiveUtil");
		field.setAccessible(true);
		field.set(aggregator, client);

		var template = ApiConfigurationVO.builder().url(baseUrl + "/plans").response(object("total")).build();
		var request = ApiRequestWithIdentity.builder().apiId("PLANS").apiConfigurationVO(template)
				.apiRequestVO(ApiRequestVO.builder().build()).build();

		assertThat(aggregator.getResponse(List.of(request)).block()).containsEntry("PLANS", 2);
	}
}
