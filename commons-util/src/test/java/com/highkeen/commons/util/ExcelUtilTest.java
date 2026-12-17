package com.highkeen.commons.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Path;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ExcelUtilTest {

	@TempDir
	Path dir;

	File file;

	@BeforeEach
	void createWorkbook() throws Exception {
		file = dir.resolve("members.xlsx").toFile();
		try (XSSFWorkbook wb = new XSSFWorkbook(); FileOutputStream out = new FileOutputStream(file)) {
			Row first = wb.createSheet("Summary").createRow(0);
			first.createCell(0).setCellValue("TOTAL");
			Row header = wb.createSheet("Members").createRow(0);
			header.createCell(0).setCellValue("NAME");
			header.createCell(2).setCellValue(2024); // gap in column 1, numeric header
			wb.write(out);
		}
	}

	@Test
	void emptySheetNameReadsTheFirstSheet() throws Exception {
		assertThat(ExcelUtil.getColumns(file, "")).containsExactly("TOTAL");
		assertThat(ExcelUtil.getColumns(file, null)).containsExactly("TOTAL");
	}

	@Test
	void namedSheetIsRead() throws Exception {
		assertThat(ExcelUtil.getColumns(file, "Members")).containsExactly("NAME", "", "2024");
	}

	@Test
	void unknownSheetOrEmptyRowIsAClearError() {
		assertThatThrownBy(() -> ExcelUtil.getColumns(file, "Missing")).isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("Sheet 'Missing' not found");
		assertThatThrownBy(() -> ExcelUtil.getColumns(file, 5, "Members")).isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("Row 5 is empty");
	}
}
