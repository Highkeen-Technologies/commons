package com.highkeen.commons.file.storage.processor.impl;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.Map;

import com.highkeen.commons.file.storage.processor.FileParser;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReaderHeaderAware;
import com.opencsv.CSVReaderHeaderAwareBuilder;
import com.opencsv.exceptions.CsvValidationException;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;

@Slf4j
public class CsvParserImpl implements FileParser {

	private InputStream inputStream;
	private char separator = ',';

	public CsvParserImpl(InputStream inputStream, char separator) {
		this.inputStream = inputStream;
		this.separator = separator;
	}

	public CsvParserImpl(InputStream inputStream) {
		this.inputStream = inputStream;
	}

	

	@Override
	public Flux<Map<String, Object>> parse() {
		return Flux.create(this::csvParse);
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public void csvParse(FluxSink<Map<String, Object>> sink) {
		Reader readerTemp = null;
		try {
			 Reader reader = new BufferedReader(new InputStreamReader(this.inputStream));
			 readerTemp=reader;
			CSVParserBuilder parser = new CSVParserBuilder().withSeparator(this.separator);
			CSVReaderHeaderAware csvReader = (CSVReaderHeaderAware) new CSVReaderHeaderAwareBuilder(reader).withCSVParser(parser.build()).build();
				
				sink.onRequest(count->{
					
					while(count-- > 0) {
						try {
							Map<String, String> data = csvReader.readMap();
							if(data ==null) {
								log.info("complete");
								sink.complete();
								try {
									reader.close();
								} catch (Exception e) {
								}
								break;
							}
							else {
								sink.next(((Map)data));
							}
							
						} catch (CsvValidationException | IOException e) {
							sink.error(e);
						}
						
					}
				});
		} catch (Exception e2) {
			if(readerTemp !=null) {
				try {
					readerTemp.close();
				} catch (IOException e) {}
			}
			sink.error(e2);
			sink.complete();
		}
		
	}

}
