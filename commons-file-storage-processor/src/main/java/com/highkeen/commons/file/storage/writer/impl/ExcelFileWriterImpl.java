package com.highkeen.commons.file.storage.writer.impl;

import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import com.highkeen.commons.file.storage.writer.FileWriter;

import lombok.AllArgsConstructor;
import reactor.core.publisher.BaseSubscriber;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.MonoSink;

public class ExcelFileWriterImpl implements FileWriter {

	private List<String> colNames;
	private Flux<Map<String, Object>> data;
	private int buffer;
	private OutputStream outputStream;

	public ExcelFileWriterImpl(OutputStream outputStream, List<String> colNames, Flux<Map<String, Object>> data) {
		this(outputStream, colNames, data, 100);
	}

	public ExcelFileWriterImpl(OutputStream outputStream, List<String> colNames, Flux<Map<String, Object>> data,
			int buffer) {

		this.outputStream = outputStream;
		this.colNames = colNames;
		this.data = data;
		this.buffer = buffer;
	}

	@Override
	public Mono<Void> write() {
		return Mono.create(this::excelWriter);

	}

	private void excelWriter(MonoSink<Void> sink) {
		SXSSFWorkbook workBook = null;
		Sheet sh = null;

		int rowNum = 0;
		try {
			workBook = new SXSSFWorkbook(buffer);
			sh = workBook.createSheet();
			sh.createFreezePane(0, 1);
			((SXSSFSheet)sh).trackAllColumnsForAutoSizing();
			CellStyle style =  workBook.createCellStyle();
			Font font = workBook.createFont();
			font.setBold(true);
			style.setFont(font);
			style.setBorderBottom(BorderStyle.THIN);
			style.setBottomBorderColor(IndexedColors.BLACK.getIndex());
			style.setBorderLeft(BorderStyle.THIN);
			style.setLeftBorderColor(IndexedColors.BLACK.getIndex());
			style.setBorderRight(BorderStyle.THIN);
			style.setRightBorderColor(IndexedColors.BLACK.getIndex());
			style.setBorderTop(BorderStyle.THIN);
			style.setTopBorderColor(IndexedColors.BLACK.getIndex());
			
			Row row = sh.createRow(rowNum);
			for (int i = 0; i < colNames.size(); i++) {
				Cell cell = row.createCell(i);
				cell.setCellValue(colNames.get(i));
				cell.setCellStyle(style);
			}
			
		} catch (Exception e) {
			sink.error(e);
			return;
		}
		CellStyle rowStyle = bordered(workBook.createCellStyle());
		CellStyle dateStyle = bordered(workBook.createCellStyle());
		dateStyle.setDataFormat(workBook.getCreationHelper().createDataFormat().getFormat("yyyy-mm-dd"));
		this.data.subscribe(new BackpressureReadySubscriber(workBook, sh, sink, rowStyle, dateStyle));

	}

	private static CellStyle bordered(CellStyle style) {
		style.setBorderBottom(BorderStyle.THIN);
		style.setBottomBorderColor(IndexedColors.BLACK.getIndex());
		style.setBorderLeft(BorderStyle.THIN);
		style.setLeftBorderColor(IndexedColors.BLACK.getIndex());
		style.setBorderRight(BorderStyle.THIN);
		style.setRightBorderColor(IndexedColors.BLACK.getIndex());
		style.setBorderTop(BorderStyle.THIN);
		style.setTopBorderColor(IndexedColors.BLACK.getIndex());
		return style;
	}

	private void writeRow(Sheet refSheet, Map<String, Object> record, CellStyle style, CellStyle dateStyle) {
		int cellnum = 0;
		int rowNum = refSheet.getLastRowNum();
		Row row = refSheet.createRow(++rowNum);
		for (String str : colNames) {
			Object value = record.get(str);
			Cell cell = row.createCell(cellnum++);
			cell.setCellStyle(style);
			if (value instanceof String text) {
				cell.setCellValue(text);
			} else if (value instanceof Boolean bool) {
				cell.setCellValue(bool);
			} else if (value instanceof Date date) {
				cell.setCellValue(date);
				cell.setCellStyle(dateStyle);
			} else if (value instanceof LocalDate date) {
				cell.setCellValue(date);
				cell.setCellStyle(dateStyle);
			} else if (value instanceof LocalDateTime dateTime) {
				cell.setCellValue(dateTime);
				cell.setCellStyle(dateStyle);
			} else if (value instanceof Number number) {
				// Integer, Long, BigDecimal, Double, ... (Excel stores every number as a double)
				cell.setCellValue(number.doubleValue());
			} else if (value instanceof Collection<?>) {
				Collection<?> values = (Collection<?>)value;
				CellRangeAddressList addressList = new CellRangeAddressList(rowNum, rowNum, cell.getColumnIndex(), cell.getColumnIndex());
				DataValidationHelper dvHelper = refSheet.getDataValidationHelper();
				String[] dropDownValues = values.stream().map(String::valueOf).toArray(String[]::new);
				DataValidationConstraint dvConstraint = dvHelper.createExplicitListConstraint(dropDownValues);
		        DataValidation validation = dvHelper.createValidation(dvConstraint, addressList);
		        validation.setSuppressDropDownArrow(true);
		        refSheet.addValidationData(validation);
			} else if (value != null) {
				cell.setCellValue(value.toString());
			}
		}

	}

	@AllArgsConstructor
	class BackpressureReadySubscriber extends BaseSubscriber<Map<String, Object>> {
		private SXSSFWorkbook workBook;
		private Sheet sheet;
		private MonoSink<Void> sink;
		// created once: a workbook holds at most ~64,000 cell styles
		private CellStyle rowStyle;
		private CellStyle dateStyle;

		@Override
		protected void hookOnSubscribe(org.reactivestreams.Subscription subscription) {
			request(1);
		}

		@Override
		protected void hookOnNext(Map<String, Object> record) {
			ExcelFileWriterImpl.this.writeRow(sheet, record, rowStyle, dateStyle);
			request(1);
		}

		@Override
		protected void hookOnError(Throwable throwable) {
			try {
				workBook.close();
			} catch (IOException e) {
				throwable.addSuppressed(e);
			}
			sink.error(throwable);
		}
		@Override
		protected void hookOnComplete() {
			try {
				for (int i = 0; i < colNames.size(); i++) {
					sheet.autoSizeColumn(i);
				}
				workBook.write(outputStream);
				workBook.close();
				sink.success();
			} catch (IOException e) {
				sink.error(e);
			}
		}

	}

}
