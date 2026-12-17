package com.highkeen.commons.file.storage.processor.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.buffer.DataBufferUtils;

import com.highkeen.commons.util.business.exception.HighkeenDataNotFoundException;
import com.highkeen.commons.util.business.exception.HighkeenException;

import reactor.test.StepVerifier;

class FileSystemStorageImplTest {

	@TempDir
	Path base;

	@Test
	void writeThenReadBothWays() throws Exception {
		FileSystemStorageImpl storage = new FileSystemStorageImpl(base.toString());
		storage.write("uploads/2026", "a.txt", new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)));

		try (InputStream in = storage.readAsInputStream("uploads/2026", "a.txt")) {
			assertThat(new String(in.readAllBytes(), StandardCharsets.UTF_8)).isEqualTo("hello");
		}
		StepVerifier.create(DataBufferUtils.join(storage.read("uploads/2026", "a.txt"))
				.map(buffer -> buffer.toString(StandardCharsets.UTF_8))).expectNext("hello").verifyComplete();
	}

	@Test
	void createAndOutputStreamMakeDirectories() throws Exception {
		FileSystemStorageImpl storage = new FileSystemStorageImpl(base.toString());
		StepVerifier.create(storage.create("reports/2026")).verifyComplete();
		assertThat(base.resolve("reports/2026")).isDirectory();

		try (OutputStream out = storage.createOutputStream("exports", "b.csv")) {
			out.write('x');
		}
		assertThat(Files.readString(base.resolve("exports/b.csv"))).isEqualTo("x");
	}

	@Test
	void missingFilesAreNotFound() {
		FileSystemStorageImpl storage = new FileSystemStorageImpl(base.toString());
		StepVerifier.create(storage.read(null, "missing.txt")).expectError(HighkeenDataNotFoundException.class)
				.verify();
		assertThatThrownBy(() -> storage.readAsInputStream(null, "missing.txt"))
				.isInstanceOf(HighkeenDataNotFoundException.class);
	}

	@Test
	void pathsOutsideTheBaseDirectoryAreRejected() {
		FileSystemStorageImpl storage = new FileSystemStorageImpl(base.resolve("store").toString());
		assertThatThrownBy(() -> storage.readAsInputStream("..", "secret.txt")).isInstanceOf(HighkeenException.class)
				.hasMessageContaining("Invalid file path");
		assertThatThrownBy(() -> storage.write(null, "../../x.txt", InputStream.nullInputStream()))
				.isInstanceOf(HighkeenException.class);
		StepVerifier.create(storage.read("a/../..", "x.txt")).expectError(HighkeenException.class).verify();
	}
}
