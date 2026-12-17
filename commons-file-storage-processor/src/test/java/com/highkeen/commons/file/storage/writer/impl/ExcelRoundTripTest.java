package com.highkeen.commons.file.storage.writer.impl;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.highkeen.commons.file.storage.processor.impl.ExcelParserImpl;

import reactor.core.publisher.Flux;

class ExcelRoundTripTest {

	@Test
	void numbersDatesAndIdsSurviveAWriteAndParse() {
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("ID", 42);
		row.put("MOBILE", 9876543210L);
		row.put("AMOUNT", new BigDecimal("1250.75"));
		row.put("RATE", 0.5d);
		row.put("ACTIVE", true);
		row.put("NAME", "Asha");
		row.put("JOINED", LocalDate.of(2026, 1, 15));
		List<String> columns = List.copyOf(row.keySet());

		ByteArrayOutputStream out = new ByteArrayOutputStream();
		new ExcelFileWriterImpl(out, columns, Flux.just(row, Map.of("NAME", "Ravi"))).write().block();

		List<Map<String, Object>> parsed = new ExcelParserImpl(new ByteArrayInputStream(out.toByteArray())).parse()
				.collectList().block();

		assertThat(parsed).hasSize(2);
		Map<String, Object> first = parsed.get(0);
		assertThat(first).containsEntry("ID", 42L).containsEntry("MOBILE", 9876543210L)
				.containsEntry("AMOUNT", 1250.75).containsEntry("RATE", 0.5).containsEntry("ACTIVE", true)
				.containsEntry("NAME", "Asha");
		assertThat(first.get("JOINED")).isInstanceOf(Date.class);
		// blank cells are left out
		assertThat(parsed.get(1)).isEqualTo(Map.of("NAME", "Ravi"));
	}

	@Test
	void missingSheetIsAnError() {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		new ExcelFileWriterImpl(out, List.of("A"), Flux.empty()).write().block();
		reactor.test.StepVerifier
				.create(new ExcelParserImpl(new ByteArrayInputStream(out.toByteArray()), "Nope").parse())
				.expectErrorMessage("Sheet 'Nope' not found").verify();
	}
}
