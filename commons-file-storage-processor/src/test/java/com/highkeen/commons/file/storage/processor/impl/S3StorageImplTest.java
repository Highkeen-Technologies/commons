package com.highkeen.commons.file.storage.processor.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.buffer.DataBufferUtils;

import com.highkeen.commons.file.storage.writer.impl.CsvWriterImpl;
import com.highkeen.commons.util.business.exception.HighkeenDataNotFoundException;
import com.highkeen.commons.util.business.exception.HighkeenException;

import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

class S3StorageImplTest {

	private final InMemoryS3Client s3 = new InMemoryS3Client();
	private final S3StorageImpl storage = new S3StorageImpl(s3, "docs", "member-service", 5, true);

	private static InputStream text(String value) {
		return new ByteArrayInputStream(value.getBytes(StandardCharsets.UTF_8));
	}

	@Test
	void smallFileIsOnePutUnderPrefixDirectoryAndName() throws Exception {
		storage.write("uploads/2026", "a.txt", text("hey"));

		assertThat(s3.calls).containsExactly("put member-service/uploads/2026/a.txt");
		assertThat(s3.objects.get("docs/member-service/uploads/2026/a.txt").contentType()).isEqualTo("text/plain");
		try (InputStream in = storage.readAsInputStream("uploads/2026", "a.txt")) {
			assertThat(new String(in.readAllBytes(), StandardCharsets.UTF_8)).isEqualTo("hey");
		}
	}

	@Test
	void largeFileIsUploadedInParts() throws Exception {
		storage.write("uploads", "big.bin", text("0123456789AB")); // parts of 5 bytes: 5 + 5 + 2

		assertThat(s3.calls).containsExactly("create member-service/uploads/big.bin", "part 1", "part 2", "part 3",
				"complete member-service/uploads/big.bin");
		StepVerifier.create(DataBufferUtils.join(storage.read("uploads", "big.bin"))
				.map(buffer -> buffer.toString(StandardCharsets.UTF_8))).expectNext("0123456789AB").verifyComplete();
	}

	@Test
	void failedInputAbortsTheUploadAndStoresNothing() {
		InputStream failing = new InputStream() {
			private int sent;

			@Override
			public int read() throws IOException {
				if (sent++ < 7) {
					return 'x';
				}
				throw new IOException("connection reset");
			}
		};

		assertThatThrownBy(() -> storage.write("uploads", "broken.bin", failing)).isInstanceOf(HighkeenException.class)
				.hasRootCauseMessage("connection reset");
		assertThat(s3.calls).contains("abort member-service/uploads/broken.bin");
		assertThat(s3.objects).isEmpty();
		assertThat(s3.uploads).isEmpty();
	}

	@Test
	void writersCanStreamIntoAnObject() throws Exception {
		try (OutputStream out = storage.createOutputStream("exports", "members.csv")) {
			new CsvWriterImpl(List.of("ID", "NAME"), Flux.just(Map.of("ID", 1, "NAME", "Asha")), out).write().block();
		}
		String csv = new String(s3.objects.get("docs/member-service/exports/members.csv").content(),
				StandardCharsets.UTF_8);
		assertThat(csv).contains("ID").contains("Asha");
	}

	@Test
	void emptyFileIsStored() {
		storage.write(null, "empty.txt", InputStream.nullInputStream());
		assertThat(s3.objects.get("docs/member-service/empty.txt").content()).isEmpty();
	}

	@Test
	void missingObjectIsNotFound() {
		assertThatThrownBy(() -> storage.readAsInputStream("uploads", "nope.txt"))
				.isInstanceOf(HighkeenDataNotFoundException.class).hasMessageContaining("nope.txt");
		StepVerifier.create(storage.read("uploads", "nope.txt")).expectError(HighkeenDataNotFoundException.class)
				.verify();
	}

	@Test
	void namesCannotEscapeThePrefix() {
		assertThatThrownBy(() -> storage.write("../billing-service", "x.txt", text("x")))
				.isInstanceOf(HighkeenException.class).hasMessageContaining("Invalid file path");
		assertThatThrownBy(() -> storage.readAsInputStream("uploads", "")).isInstanceOf(HighkeenException.class);
		StepVerifier.create(storage.create("a/../../b")).expectError(HighkeenException.class).verify();
		StepVerifier.create(storage.create("reports/2026")).verifyComplete();
		assertThat(storage.key("\\uploads\\2026\\", "./a.txt")).isEqualTo("member-service/uploads/2026/a.txt");
	}

	@Test
	void closeClosesOnlyAClientItCreated() {
		storage.close();
		assertThat(s3.closed).isTrue();

		InMemoryS3Client shared = new InMemoryS3Client();
		new S3StorageImpl(shared, "docs", null).close();
		assertThat(shared.closed).isFalse();
	}
}
