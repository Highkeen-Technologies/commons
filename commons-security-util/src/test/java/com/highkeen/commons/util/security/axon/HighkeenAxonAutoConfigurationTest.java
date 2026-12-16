package com.highkeen.commons.util.security.axon;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import org.axonframework.messaging.commandhandling.CommandMessage;
import org.axonframework.messaging.commandhandling.annotation.CommandHandler;
import org.axonframework.messaging.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.core.Metadata;
import org.axonframework.messaging.eventhandling.EventMessage;
import org.axonframework.messaging.eventhandling.annotation.EventHandler;
import org.axonframework.messaging.eventhandling.gateway.EventAppender;
import org.axonframework.messaging.eventhandling.processing.streaming.token.store.TokenStore;
import org.axonframework.messaging.eventhandling.processing.streaming.token.store.inmemory.InMemoryTokenStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import com.highkeen.commons.security.audit.AuditMetadata;
import com.highkeen.commons.util.AuditUtil;
import com.highkeen.commons.util.business.exception.HighkeenDataNotFoundException;

import jakarta.validation.constraints.NotBlank;

/**
 * Boots Spring Boot + Axon 5 with this module's auto-configuration and checks the audit and validation wiring.
 */
@SpringBootTest(classes = HighkeenAxonAutoConfigurationTest.TestApp.class, properties = {
		"axon.axonserver.enabled=false" })
class HighkeenAxonAutoConfigurationTest {

	@Autowired
	CommandGateway commandGateway;

	@Autowired
	Recorder recorder;

	@AfterEach
	void clearSecurityContext() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void authenticatedUserIsCopiedToCommandEventAndAuditUtil() throws Exception {
		authenticateAs("alice", "ORG-1");

		send(new RenameThing("thing-1", "new name"));

		Map<String, String> commandMetadata = recorder.command("thing-1").get(10, TimeUnit.SECONDS);
		assertThat(commandMetadata).containsEntry(AuditMetadata.WHO, "alice")
				.containsEntry(AuditMetadata.ORG_CODE, "ORG-1")
				.containsEntry(AuditMetadata.USER_TYPE, "MEMBER");

		HandledEvent event = recorder.event("thing-1").get(10, TimeUnit.SECONDS);
		assertThat(event.metadata()).containsEntry(AuditMetadata.WHO, "alice")
				.containsEntry(AuditMetadata.ORG_CODE, "ORG-1");
		assertThat(event.auditUtilUser()).isEqualTo("alice");
	}

	@Test
	void explicitMetadataIsKeptAndMissingUserIsAnonymous() throws Exception {
		commandGateway.send(new RenameThing("thing-2", "by job"), Metadata.with(AuditMetadata.WHO, "batch-job"))
				.getResultMessage().get(10, TimeUnit.SECONDS);
		assertThat(recorder.event("thing-2").get(10, TimeUnit.SECONDS).metadata())
				.containsEntry(AuditMetadata.WHO, "batch-job");

		send(new RenameThing("thing-3", "nobody"));
		assertThat(recorder.event("thing-3").get(10, TimeUnit.SECONDS).metadata())
				.containsEntry(AuditMetadata.WHO, AuditMetadata.ANONYMOUS);
	}

	@Test
	void invalidCommandIsRejectedByBeanValidation() {
		assertThatThrownBy(() -> send(new RenameThing("thing-4", " "))).hasStackTraceContaining("newName");
		assertThat(recorder.commands).doesNotContainKey("thing-4");
	}

	@Test
	void highkeenExceptionFromHandlerReachesCaller() {
		assertThatThrownBy(() -> send(new FailThing("thing-5")))
				.hasCauseInstanceOf(HighkeenDataNotFoundException.class)
				.cause().hasMessage("Thing not found");
	}

	private void send(Object command) throws Exception {
		commandGateway.send(command).getResultMessage().get(10, TimeUnit.SECONDS);
	}

	private static void authenticateAs(String user, String orgCode) {
		Jwt jwt = Jwt.withTokenValue("token").header("alg", "none").subject(user).claim("preferred_username", user)
				.claim("orgCode", orgCode).claim("userType", "MEMBER").issuedAt(Instant.now())
				.expiresAt(Instant.now().plusSeconds(60)).build();
		SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, List.of()));
	}

	// ---- test application ----

	public record RenameThing(String id, @NotBlank String newName) {
	}

	public record FailThing(String id) {
	}

	public record ThingRenamed(String id, String newName) {
	}

	record HandledEvent(Map<String, String> metadata, String auditUtilUser) {
	}

	@SpringBootApplication
	@Import({ Recorder.class, ThingHandlers.class })
	static class TestApp {

		/** In services the token store comes from OpenDCB; an in-memory one is enough here. */
		@Bean
		TokenStore tokenStore() {
			return new InMemoryTokenStore();
		}
	}

	static class Recorder {
		final Map<String, CompletableFuture<Map<String, String>>> commands = new ConcurrentHashMap<>();
		final Map<String, CompletableFuture<HandledEvent>> events = new ConcurrentHashMap<>();

		CompletableFuture<Map<String, String>> command(String id) {
			return commands.computeIfAbsent(id, k -> new CompletableFuture<>());
		}

		CompletableFuture<HandledEvent> event(String id) {
			return events.computeIfAbsent(id, k -> new CompletableFuture<>());
		}
	}

	static class ThingHandlers {

		private final Recorder recorder;

		ThingHandlers(Recorder recorder) {
			this.recorder = recorder;
		}

		@CommandHandler
		void handle(RenameThing command, CommandMessage message, EventAppender appender) {
			recorder.command(command.id()).complete(Map.copyOf(message.metadata()));
			appender.append(new ThingRenamed(command.id(), command.newName()));
		}

		@CommandHandler
		void handle(FailThing command) {
			throw new HighkeenDataNotFoundException("ERR-01", "Thing not found");
		}

		@EventHandler
		void on(ThingRenamed event, EventMessage message) {
			recorder.event(event.id()).complete(new HandledEvent(Map.copyOf(message.metadata()), AuditUtil.getCurrentUserId()));
		}
	}
}
