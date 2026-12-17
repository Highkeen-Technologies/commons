package com.highkeen.commons.file.storage.processor.impl;

import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.util.StringUtils;

import com.highkeen.commons.exception.message.ExceptionMessage;
import com.highkeen.commons.file.storage.processor.FileParser;
import com.highkeen.commons.util.business.exception.HighkeenException;

import reactor.core.publisher.Flux;

/**
 * Streams the rows of an {@code .xlsx} or {@code .xls} sheet as {@code Map}s keyed by the header row.
 * <p>
 * Cell values: text → {@code String}; boolean → {@code Boolean}; date-formatted numbers → {@code java.util.Date};
 * whole numbers → {@code Long} (so IDs and phone numbers keep all digits); other numbers → {@code Double}; formulas →
 * their cached result. Blank cells are left out of the row map, and completely empty rows are skipped.
 */
public class ExcelParserImpl implements FileParser {

	private final InputStream inputStream;
	private final String sheetName;
	private final int headerRowNum;
	private final int dataRowNum;

	public ExcelParserImpl(InputStream inputStream) {
		this(inputStream, 0, 1);
	}

	public ExcelParserImpl(InputStream inputStream, int headerRowNum, int dataRowNum) {
		this(inputStream, headerRowNum, dataRowNum, null);
	}

	public ExcelParserImpl(InputStream inputStream, String sheetName) {
		this(inputStream, 0, 1, sheetName);
	}

	/**
	 * @param inputStream  the workbook
	 * @param headerRowNum zero-based index of the header row
	 * @param dataRowNum   zero-based index of the first data row; must be after the header row
	 * @param sheetName    the sheet to read, or {@code null} / empty for the first sheet
	 */
	public ExcelParserImpl(InputStream inputStream, int headerRowNum, int dataRowNum, String sheetName) {
		if (headerRowNum < 0 || dataRowNum <= headerRowNum) {
			throw new HighkeenException(ExceptionMessage.INVALID_DATA.getErrorCd(),
					"Header row must be zero or more and the first data row must come after it");
		}
		this.inputStream = inputStream;
		this.headerRowNum = headerRowNum;
		this.dataRowNum = dataRowNum;
		this.sheetName = sheetName;
	}

	@Override
	public Flux<Map<String, Object>> parse() {
		return Flux.using(() -> WorkbookFactory.create(inputStream), this::rows, ExcelParserImpl::closeQuietly);
	}

	private Flux<Map<String, Object>> rows(Workbook workbook) {
		Sheet sheet = StringUtils.hasText(sheetName) ? workbook.getSheet(sheetName) : workbook.getSheetAt(0);
		if (sheet == null) {
			return Flux.error(new HighkeenException(ExceptionMessage.INVALID_DATA.getErrorCd(),
					"Sheet '" + sheetName + "' not found"));
		}
		Row header = sheet.getRow(headerRowNum);
		if (header == null) {
			return Flux.error(new HighkeenException(ExceptionMessage.INVALID_DATA.getErrorCd(),
					"Header row " + headerRowNum + " is empty"));
		}
		Map<Integer, String> headers = headerNames(header);
		int rowCount = Math.max(0, sheet.getLastRowNum() - dataRowNum + 1);
		return Flux.range(dataRowNum, rowCount)
				.map(sheet::getRow)
				.map(row -> toMap(row, headers))
				.filter(map -> !map.isEmpty());
	}

	/** Column index → header name, for every non-blank header cell. */
	private static Map<Integer, String> headerNames(Row header) {
		DataFormatter formatter = new DataFormatter();
		Map<Integer, String> headers = new LinkedHashMap<>();
		for (Cell cell : header) {
			String name = formatter.formatCellValue(cell).trim();
			if (!name.isEmpty()) {
				headers.put(cell.getColumnIndex(), name);
			}
		}
		return headers;
	}

	private static Map<String, Object> toMap(Row row, Map<Integer, String> headers) {
		Map<String, Object> map = new LinkedHashMap<>();
		if (row == null) {
			return map;
		}
		headers.forEach((column, name) -> {
			Object value = value(row.getCell(column));
			if (value != null) {
				map.put(name, value);
			}
		});
		return map;
	}

	private static Object value(Cell cell) {
		if (cell == null) {
			return null;
		}
		CellType type = cell.getCellType() == CellType.FORMULA ? cell.getCachedFormulaResultType() : cell.getCellType();
		return switch (type) {
		case STRING -> {
			String text = cell.getStringCellValue();
			yield text.isEmpty() ? null : text;
		}
		case BOOLEAN -> cell.getBooleanCellValue();
		case NUMERIC -> {
			if (DateUtil.isCellDateFormatted(cell)) {
				yield cell.getDateCellValue();
			}
			double number = cell.getNumericCellValue();
			yield number == Math.rint(number) && Math.abs(number) < 9.0e15 ? (Object) (long) number : number;
		}
		default -> null;
		};
	}

	private static void closeQuietly(Workbook workbook) {
		try {
			workbook.close();
		} catch (IOException e) {
			// nothing useful to do; the data has been read
		}
	}
}
