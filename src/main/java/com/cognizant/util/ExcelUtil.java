package com.cognizant.util;

import java.io.FileInputStream;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

public class ExcelUtil {
	public static String getCellData(String filePath, String sheetName, int rowNum, int colNum) {
		try (FileInputStream input = new FileInputStream(filePath);
				Workbook workbook = WorkbookFactory.create(input)) {
			Cell cell = workbook.getSheet(sheetName).getRow(rowNum).getCell(colNum);
			return new DataFormatter().formatCellValue(cell);
		} catch (Exception e) {
			return "";
		}
	}

	public String[][] getMultipleData(String sheetName) {
		String filePath = System.getProperty("user.dir") + "/src/test/resources/TestData/ListingTestData.xlsx";
		try (FileInputStream input = new FileInputStream(filePath);
				Workbook workbook = WorkbookFactory.create(input)) {
			Sheet sheet = workbook.getSheet(sheetName);
			int rowCount = sheet.getPhysicalNumberOfRows();
			int cellCount = sheet.getRow(0).getPhysicalNumberOfCells();
			String[][] data = new String[rowCount][cellCount];
			DataFormatter formatter = new DataFormatter();

			for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
				Row row = sheet.getRow(rowIndex);
				for (int cellIndex = 0; cellIndex < cellCount; cellIndex++) {
					Cell cell = row == null ? null : row.getCell(cellIndex);
					data[rowIndex][cellIndex] = formatter.formatCellValue(cell);
				}
			}
			return data;
		} catch (Exception e) {
			throw new RuntimeException("Unable to read Excel sheet: " + sheetName, e);
		}
	}
}
