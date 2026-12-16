package com.highkeen.commons.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.EncryptedDocumentException;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.Cell;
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
			String extention=fileName.substring(fileName.lastIndexOf(".")+1);
			
			if("xlsx".equalsIgnoreCase(extention)) {
				wb = new XSSFWorkbook(excelFile);
			}
			else if("xls".equalsIgnoreCase(extention)) {
				wb = new HSSFWorkbook(excelFile);
			}
			else {
				throw new IllegalArgumentException("invalid file "+fileName);
			}
			Sheet sheet =null;
            if(StringUtils.isEmpty(sheetName)) {
            	sheet=wb.getSheet(sheetName);
            }
            else {
            	sheet = wb.getSheetAt(0);
            }
			
			Row row = sheet.getRow(rowNumber);
			List<String> columns = new ArrayList<>();
			short minColIx = row.getFirstCellNum();
			short maxColIx = row.getLastCellNum();
			for (short colIx = minColIx; colIx < maxColIx; colIx++) {
				Cell cell = row.getCell(colIx);
				columns.add(cell.getRichStringCellValue().toString());
			}
			return columns;
		} finally {
			if (wb!=null) {
				wb.close();
			}
			
		}
	}
	

}
