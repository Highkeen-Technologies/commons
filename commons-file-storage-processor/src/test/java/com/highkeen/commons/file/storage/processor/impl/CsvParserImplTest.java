package com.highkeen.commons.file.storage.processor.impl;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;

import reactor.test.StepVerifier;

class CsvParserImplTest {

	private static InputStream csv(String text) {
		return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
	}

	@Test
	void eachRowBecomesAMapKeyedByHeader() {
		var parser = new CsvParserImpl(csv("name,city\nAsha,Kolkata\nRavi,Pune\n"));

		StepVerifier.create(parser.parse())
				.expectNext(Map.of("name", "Asha", "city", "Kolkata"))
				.expectNext(Map.of("name", "Ravi", "city", "Pune"))
				.verifyComplete();
	}

	@Test
	void customSeparatorAndQuotedValues() {
		var parser = new CsvParserImpl(csv("name;note\n\"Sen, Asha\";\"says \"\"hi\"\"\"\n"), ';');

		StepVerifier.create(parser.parse())
				.expectNext(Map.of("name", "Sen, Asha", "note", "says \"hi\""))
				.verifyComplete();
	}

	@Test
	void unicodeIsReadAsUtf8() {
		var parser = new CsvParserImpl(csv("name\nঅশা\n"));

		StepVerifier.create(parser.parse()).expectNext(Map.of("name", "অশা")).verifyComplete();
	}

	@Test
	void headerOnlyGivesNoRows() {
		StepVerifier.create(new CsvParserImpl(csv("name,city\n")).parse()).verifyComplete();
	}

	@Test
	void rowsAreReadOnDemand() {
		var parser = new CsvParserImpl(csv("n\n1\n2\n3\n4\n"));

		StepVerifier.create(parser.parse(), 1)
				.expectNext(Map.of("n", "1"))
				.expectNoEvent(Duration.ofMillis(50))
				.thenRequest(2)
				.expectNext(Map.of("n", "2"), Map.of("n", "3"))
				.thenRequest(10)
				.expectNext(Map.of("n", "4"))
				.verifyComplete();
	}

	@Test
	void rowWithWrongColumnCountFails() {
		var parser = new CsvParserImpl(csv("name,city\nAsha,Kolkata,extra\n"));

		StepVerifier.create(parser.parse())
				.expectErrorMatches(e -> e instanceof IOException && e.getMessage().contains("3 values"))
				.verify(Duration.ofSeconds(5));
	}

	@Test
	void unreadableStreamFails() {
		InputStream broken = new InputStream() {
			@Override
			public int read() throws IOException {
				throw new IOException("disk gone");
			}
		};

		StepVerifier.create(new CsvParserImpl(broken).parse())
				.expectErrorMatches(e -> e instanceof IOException && "disk gone".equals(e.getMessage()))
				.verify(Duration.ofSeconds(5));
	}

	@Test
	void rowKeepsColumnOrder() {
		var parser = new CsvParserImpl(csv("z,a,m,b\n1,2,3,4\n"));

		StepVerifier.create(parser.parse())
				.assertNext(row -> assertThat(row.keySet()).containsExactly("z", "a", "m", "b"))
				.verifyComplete();
	}

	@Test
	void blankLinesAreSkipped() {
		var parser = new CsvParserImpl(csv("\nname\nAsha\n\nRavi\n\n"));

		StepVerifier.create(parser.parse())
				.expectNext(Map.of("name", "Asha"), Map.of("name", "Ravi"))
				.verifyComplete();
	}

	@Test
	void emptyInputGivesNoRows() {
		StepVerifier.create(new CsvParserImpl(csv("")).parse()).verifyComplete();
	}

	@Test
	void streamIsClosedOnCompleteAndOnCancel() {
		AtomicBoolean closedAfterComplete = new AtomicBoolean();
		new CsvParserImpl(tracking("n\n1\n", closedAfterComplete)).parse().blockLast();
		assertThat(closedAfterComplete).isTrue();

		AtomicBoolean closedAfterCancel = new AtomicBoolean();
		StepVerifier.create(new CsvParserImpl(tracking("n\n1\n2\n3\n", closedAfterCancel)).parse().take(1))
				.expectNextCount(1)
				.verifyComplete();
		assertThat(closedAfterCancel).isTrue();
	}

	private static InputStream tracking(String text, AtomicBoolean closed) {
		return new FilterInputStream(csv(text)) {
			@Override
			public void close() throws IOException {
				closed.set(true);
				super.close();
			}
		};
	}
}
