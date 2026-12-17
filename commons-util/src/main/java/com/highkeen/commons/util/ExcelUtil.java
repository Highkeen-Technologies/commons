package com.highkeen.commons.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.EncryptedDocumentException;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.util.StringUtils;

public class ExcelUtil {
	
	public static List<String> getColumns(File file,String sheetName) throws EncryptedDocumentException, IOException, InvalidFormatException {
		return getColumns(file, 0,sheetName);
	}
	
	
	public static List<String> getColumns(File file,int rowNumber,String sheetName) throws EncryptedDocumentException, IOException, InvalidFormatException {
		Workbook wb= null;
		try(FileInputStream excelFile = new FileInputStream(file);) {
			
			
			String fileName=file.getName();
			String extension=fileName.substring(fileName.lastIndexOf(".")+1);
			
			if("xlsx".equalsIgnoreCase(extension)) {
				wb = new XSSFWorkbook(excelFile);
			}
			else if("xls".equalsIgnoreCase(extension)) {
				wb = new HSSFWorkbook(excelFile);
			}
			else {
				throw new IllegalArgumentException("invalid file "+fileName);
			}
			Sheet sheet = !StringUtils.hasLength(sheetName) ? wb.getSheetAt(0) : wb.getSheet(sheetName);
			if (sheet == null) {
				throw new IllegalArgumentException("Sheet '" + sheetName + "' not found in " + fileName);
			}
			Row row = sheet.getRow(rowNumber);
			if (row == null) {
				throw new IllegalArgumentException("Row " + rowNumber + " is empty in " + fileName);
			}
			DataFormatter formatter = new DataFormatter();
			List<String> columns = new ArrayList<>();
			for (int colIx = row.getFirstCellNum(); colIx < row.getLastCellNum(); colIx++) {
				// formatted text works for any cell type (a numeric header like 2024 included); gaps become ""
				columns.add(formatter.formatCellValue(row.getCell(colIx)));
			}
			return columns;
		} finally {
			if (wb!=null) {
				wb.close();
			}
			
		}
	}
	

}
