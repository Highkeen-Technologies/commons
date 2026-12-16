package com.highkeen.commons.file.storage.processor.impl;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.openxml4j.exceptions.OLE2NotOfficeXmlFileException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.highkeen.commons.exception.message.ExceptionMessage;
import com.highkeen.commons.file.storage.processor.FileParser;
import com.highkeen.commons.util.business.exception.HighkeenException;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;

@Slf4j
public class ExcelParserImpl implements FileParser {

	private InputStream inputStream;
	private String sheetName;
	private AtomicInteger startDataRowNum;
	private List<String> headerNames;
	private final int headerRowNum;
	

	public ExcelParserImpl(InputStream inputStream) {

		this(inputStream, 0, 1);
	}

	public ExcelParserImpl(InputStream inputStream, int headerRowNum, int dataRowNum) {

		this(inputStream, headerRowNum, dataRowNum, null);
	}

	public ExcelParserImpl(InputStream inputStream, int headerRowNum, int dataRowNum, String sheetName) {
		this.inputStream = inputStream;
		if(dataRowNum<headerRowNum) {
			throw new HighkeenException(ExceptionMessage.INVALID_DATA.getErrorCd(), "Data Row Num cannot be greater than Header Row Num");
		}
		else if(!(headerRowNum>=0) || !(dataRowNum>=headerRowNum+1)) {
			throw new HighkeenException(ExceptionMessage.INVALID_DATA.getErrorCd(), "Header RowNum and DataRowNum must be positive values");

		}
		this.headerRowNum = headerRowNum;
		this.startDataRowNum=new AtomicInteger(dataRowNum);
		this.sheetName = sheetName;
	}

	public ExcelParserImpl(InputStream inputStream, String sheetName) {
		this(inputStream, 0, 1, sheetName);
	}

	@Override
	public Flux<Map<String, Object>> parse() {
		return Flux.create(this::sheetMapper);
	}

	private Map<String, Object> getRow(Sheet sheet) {
		Map<String, Object> map = new LinkedHashMap<String, Object>();

		Row row = sheet.getRow(startDataRowNum.intValue());
		Iterator<Cell> cellIterator = row.cellIterator();
		int i = 0;
		while (cellIterator.hasNext()) {
			Cell cell = cellIterator.next();
			
			switch (cell.getCellType()) {
			case STRING:
			default:
				map.put(headerNames.get(i), cell.getStringCellValue());
				break;
			case BOOLEAN:
				map.put(headerNames.get(i), cell.getBooleanCellValue());
				break;
			case NUMERIC:
				if(headerNames.get(i).equals("MOBILE_NO")) {
					String plainString = BigDecimal.valueOf(cell.getNumericCellValue()).toPlainString();
					map.put(headerNames.get(i), plainString);
				}else {
					map.put(headerNames.get(i), cell.getNumericCellValue());
				}

				break;

			}
			i++;
		}
		startDataRowNum.incrementAndGet();
		return map;

	}

	private void sheetMapper(FluxSink<Map<String, Object>> sink) {
		Workbook workbook = null;
		Sheet sheet = null;

		try {
			try {
				workbook = new XSSFWorkbook(inputStream);
			} catch (OLE2NotOfficeXmlFileException e) {
				workbook = new HSSFWorkbook(inputStream);
			}
			
			sheet = org.springframework.util.StringUtils.isEmpty(sheetName) ? workbook.getSheetAt(0)
					: workbook.getSheet(sheetName);
			buildHeaderNames(sheet);
		} catch (Exception e) {
			sink.error(e);
			sink.complete();
			return;
		} finally {
			if (workbook != null) {
				try {
					workbook.close();
				} catch (IOException e) {
				}
			}
		}

		int lastRowNum = sheet.getLastRowNum();
		Workbook refWorkBook = workbook;
		Sheet refSheet = sheet;
		sink.onRequest(count -> {
			while (count > 0) {
				if (startDataRowNum.intValue() > lastRowNum) {
					try {
						refWorkBook.close();
					} catch (Exception e) {
					}
					sink.complete();
					startDataRowNum.set(1);
				}
				sink.next(this.getRow(refSheet));
				count--;
			}
		});

	}

	private void buildHeaderNames(Sheet sheet) {

		Row row = sheet.getRow(headerRowNum);
		this.headerNames = new ArrayList<>();
		Iterator<Cell> cellIterator = row.cellIterator();
		while (cellIterator.hasNext()) {
			Cell cell = cellIterator.next();
			headerNames.add(cell.getStringCellValue());
		}
	}

}
