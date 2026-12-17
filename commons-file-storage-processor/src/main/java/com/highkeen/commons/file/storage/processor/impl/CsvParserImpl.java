package com.highkeen.commons.file.storage.processor.impl;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import com.highkeen.commons.file.storage.processor.FileParser;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvValidationException;

import reactor.core.publisher.Flux;
import reactor.core.publisher.SynchronousSink;

/**
 * Reads a CSV file (UTF-8) as one {@code Map} per data row: header name to cell value, in column order. The first
 * line is the header. Rows are read on demand and the reader is closed when the {@code Flux} completes, fails or is
 * cancelled. An empty input gives no rows; blank lines are skipped. A row with a different number of columns than
 * the header, or a read error, fails the {@code Flux} with an {@link IOException}.
 */
public class CsvParserImpl implements FileParser {

	private final InputStream inputStream;
	private final char separator;

	public CsvParserImpl(InputStream inputStream, char separator) {
		this.inputStream = inputStream;
		this.separator = separator;
	}

	public CsvParserImpl(InputStream inputStream) {
		this(inputStream, ',');
	}

	@Override
	public Flux<Map<String, Object>> parse() {
		return Flux.generate(this::open, this::next, CsvParserImpl::closeQuietly);
	}

	private State open() {
		// verifyReader(false): read errors are thrown instead of being taken as end of file
		CSVReader reader = new CSVReaderBuilder(
				new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8)))
				.withCSVParser(new CSVParserBuilder().withSeparator(separator).build())
				.withVerifyReader(false)
				.build();
		return new State(reader);
	}

	private State next(State state, SynchronousSink<Map<String, Object>> sink) {
		try {
			if (state.header == null) {
				state.header = readNonBlank(state.reader);
				if (state.header == null) {
					sink.complete();
					return state;
				}
			}
			String[] values = readNonBlank(state.reader);
			if (values == null) {
				sink.complete();
				return state;
			}
			if (values.length != state.header.length) {
				throw new IOException(String.format("Line %d has %d values but the header has %d columns",
						state.reader.getLinesRead(), values.length, state.header.length));
			}
			Map<String, Object> row = new LinkedHashMap<>();
			for (int i = 0; i < values.length; i++) {
				row.put(state.header[i], values[i]);
			}
			sink.next(row);
		} catch (IOException | CsvValidationException | UncheckedIOException e) {
			sink.error(e instanceof UncheckedIOException u ? u.getCause() : e);
		}
		return state;
	}

	private static String[] readNonBlank(CSVReader reader) throws IOException, CsvValidationException {
		String[] values;
		do {
			values = reader.readNext();
		} while (values != null && values.length == 1 && values[0].isEmpty());
		return values;
	}

	private static void closeQuietly(State state) {
		try {
			state.reader.close();
		} catch (IOException e) {
			// nothing more to do: the Flux has already ended
		}
	}

	private static final class State {
		private final CSVReader reader;
		private String[] header;

		private State(CSVReader reader) {
			this.reader = reader;
		}
	}
}
