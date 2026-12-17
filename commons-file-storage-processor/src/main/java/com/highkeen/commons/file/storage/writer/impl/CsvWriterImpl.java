package com.highkeen.commons.file.storage.writer.impl;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import com.highkeen.commons.file.storage.writer.FileWriter;
import com.opencsv.CSVWriter;
import com.opencsv.ICSVWriter;

import reactor.core.publisher.BaseSubscriber;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.MonoSink;

public class CsvWriterImpl implements FileWriter {

	private List<String> headerNames;
	private Flux<Map<String, Object>> data;
	private int buffer;
	private OutputStream outputStream;
	private boolean noQuoteCharacter;
	private char separator;

	public CsvWriterImpl(List<String> headerNames, Flux<Map<String, Object>> data, OutputStream outputStream) {
		this(headerNames, data, 100, outputStream, true, ',');
	}

	public CsvWriterImpl(List<String> headerNames, Flux<Map<String, Object>> data, int buffer,
			OutputStream outputStream, boolean noQuoteCharacter, char separator) {

		this.headerNames = headerNames;
		this.data = data;
		this.buffer = buffer;
		this.outputStream = outputStream;
		this.noQuoteCharacter = noQuoteCharacter;
		this.separator = separator;
	}

	@Override
	public Mono<Void> write() {
		return Mono.create(this::csvWrite);

	}

	public void csvWrite(MonoSink<Void> sink) {
		CSVWriter csvWriter = null;
		try {
			OutputStreamWriter writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
			csvWriter = new CSVWriter(writer, separator,
					noQuoteCharacter ? CSVWriter.NO_QUOTE_CHARACTER : CSVWriter.DEFAULT_QUOTE_CHARACTER,
					ICSVWriter.NO_ESCAPE_CHARACTER, ICSVWriter.DEFAULT_LINE_END);
			csvWriter.writeNext(headerNames.stream().toArray(String[]::new));
		} catch (Exception ex) {
			if (csvWriter != null) {
				try {
					csvWriter.close();
				} catch (IOException e) {

				}
			}
			sink.error(ex);

			return;
		}
		BackpressureReadySubscriber subscriber = new BackpressureReadySubscriber(csvWriter, sink);
		// stop reading the data if the caller cancels the write
		sink.onCancel(subscriber);
		this.data.subscribe(subscriber);

	}

	public void writeRow(CSVWriter csvWriter, Map<String, Object> record) {
		String[] str = new String[headerNames.size()];
		int k = 0;
		for (String colName : headerNames) {
			Object value = record.get(colName);
			if (null != value) {
				str[k] = value.toString();
			}
			k++;
		}
		csvWriter.writeNext(str);
	}

	class BackpressureReadySubscriber extends BaseSubscriber<Map<String, Object>> {
		private CSVWriter csvWriter;
		private MonoSink<Void> sink;
		private int count = 1;

		public BackpressureReadySubscriber(CSVWriter csvWriter, MonoSink<Void> sink) {
			super();
			this.csvWriter = csvWriter;
			this.sink = sink;
		}

		@Override
		protected void hookOnSubscribe(org.reactivestreams.Subscription subscription) {
			request(1);
		}

		@Override
		protected void hookOnNext(Map<String, Object> record) {
			CsvWriterImpl.this.writeRow(csvWriter, record);
			count++;

			if (count > buffer) {
				count = 1;
				try {
					csvWriter.flush();
				} catch (IOException e) {

				}
			}
			request(1);
		}

		@Override
		protected void hookOnError(Throwable throwable) {
			try {
				csvWriter.close();
			} catch (IOException e) {
				throwable.addSuppressed(e);
			}
			sink.error(throwable);
		}

		@Override
		protected void hookOnCancel() {
			try {
				csvWriter.close();
			} catch (IOException e) {
				// cancelled: nobody is waiting for the result
			}
		}

		@Override
		protected void hookOnComplete() {
			try {
				csvWriter.close();
				sink.success();

			} catch (IOException e) {
				sink.error(e);
			}
		}

	}

}