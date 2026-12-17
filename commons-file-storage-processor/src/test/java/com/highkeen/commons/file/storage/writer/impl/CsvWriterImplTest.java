package com.highkeen.commons.file.storage.writer.impl;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;

import com.highkeen.commons.file.storage.processor.impl.CsvParserImpl;

import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

class CsvWriterImplTest {

	private final ByteArrayOutputStream out = new ByteArrayOutputStream();

	private String written() {
		return out.toString(StandardCharsets.UTF_8);
	}

	@Test
	void writesHeaderThenRowsInHeaderOrder() {
		Map<String, Object> asha = new HashMap<>();
		asha.put("city", "Kolkata");
		asha.put("name", "Asha");
		asha.put("ignored", "x");
		Map<String, Object> ravi = new HashMap<>();
		ravi.put("name", "Ravi");
		ravi.put("age", 35);

		StepVerifier.create(new CsvWriterImpl(List.of("name", "city", "age"), Flux.just(asha, ravi), out).write())
				.verifyComplete();

		assertThat(written()).isEqualTo("name,city,age\nAsha,Kolkata,\nRavi,,35\n");
	}

	@Test
	void quotingAndCustomSeparator() {
		Flux<Map<String, Object>> rows = Flux.just(Map.of("name", "Sen; Asha"));

		StepVerifier.create(new CsvWriterImpl(List.of("name"), rows, 100, out, false, ';').write()).verifyComplete();

		assertThat(written()).isEqualTo("\"name\"\n\"Sen; Asha\"\n");
	}

	@Test
	void emptyDataWritesOnlyHeader() {
		StepVerifier.create(new CsvWriterImpl(List.of("a", "b"), Flux.empty(), out).write()).verifyComplete();

		assertThat(written()).isEqualTo("a,b\n");
	}

	@Test
	void manyRowsWithSmallBufferRoundTripThroughParser() {
		Flux<Map<String, Object>> rows = Flux.range(1, 1_000).map(i -> Map.of("id", i, "name", "member-" + i));

		StepVerifier.create(new CsvWriterImpl(List.of("id", "name"), rows, 7, out, true, ',').write())
				.verifyComplete();

		StepVerifier.create(new CsvParserImpl(new java.io.ByteArrayInputStream(out.toByteArray())).parse()
				.map(row -> row.get("id")).collectList())
				.assertNext(ids -> assertThat(ids)
						.containsExactlyElementsOf(IntStream.rangeClosed(1, 1_000).mapToObj(String::valueOf).toList()))
				.verifyComplete();
	}

	@Test
	void failingDataFailsTheWrite() {
		Flux<Map<String, Object>> rows = Flux.concat(Flux.just(Map.of("a", 1)),
				Flux.error(new IllegalStateException("db down")));

		StepVerifier.create(new CsvWriterImpl(List.of("a"), rows, out).write())
				.expectErrorMessage("db down")
				.verify(Duration.ofSeconds(5));
	}

	@Test
	void outputFailureFailsTheWrite() {
		var broken = new java.io.OutputStream() {
			@Override
			public void write(int b) throws IOException {
				throw new IOException("disk full");
			}
		};
		Flux<Map<String, Object>> rows = Flux.range(1, 10).map(i -> Map.of("a", i));

		StepVerifier.create(new CsvWriterImpl(List.of("a"), rows, broken).write())
				.expectError(IOException.class)
				.verify(Duration.ofSeconds(5));
	}

	@Test
	void cancellingTheWriteCancelsTheData() {
		AtomicBoolean cancelled = new AtomicBoolean();
		AtomicInteger produced = new AtomicInteger();
		Flux<Map<String, Object>> endless = Flux.interval(Duration.ofMillis(1))
				.map(i -> Map.<String, Object>of("a", produced.incrementAndGet()))
				.doOnCancel(() -> cancelled.set(true));

		Disposable write = new CsvWriterImpl(List.of("a"), endless, out).write().subscribe();
		Awaitility.await().atMost(Duration.ofSeconds(5)).until(() -> produced.get() > 10);
		write.dispose();

		assertThat(cancelled).isTrue();
	}
}
