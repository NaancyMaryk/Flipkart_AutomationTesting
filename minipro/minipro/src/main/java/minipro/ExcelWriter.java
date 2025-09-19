package minipro;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class ExcelWriter {

    /**
     * Writes specific, final test results to an Excel file.
     * This method is designed to extract key data points from a log list
     * and present them in a clear, single-row summary table.
     *
     * @param filePath The path where the Excel file will be saved.
     * @param data     The list of strings containing log messages and final results.
     */
    public static void writeToExcel(String filePath, List<String> data) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Test Results Summary");
        
        // Create a style for the header cells to make them bold.
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // Create the header row with all required columns
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("First Product Amount");
        headerRow.createCell(1).setCellValue("Revised Total");
        headerRow.createCell(2).setCellValue("Expected Output");
        headerRow.createCell(3).setCellValue("Actual Output");
        headerRow.createCell(4).setCellValue("Result");
        
        // Apply the bold style to the headers
        for (int i = 0; i < 5; i++) {
            headerRow.getCell(i).setCellStyle(headerStyle);
        }

        // Initialize variables to hold the extracted data
        String firstProductAmount = "";
        String revisedTotal = "";
        String expectedOutput = "";
        String actualOutput = "";
        String resultStatus = "";

        // Loop through the data to find the specific values
        for (String message : data) {
            if (message.startsWith("Value of the first product: ")) {
                firstProductAmount = message.split(": ")[1];
            } else if (message.startsWith("The total amount after adding the second element is ")) {
                revisedTotal = message.split("is ")[1];
            } else if (message.startsWith("FINAL_RESULT:")) {
                String[] parts = message.split(":");
                // The expected format is "FINAL_RESULT:<expected>:<actual>:<status>"
                expectedOutput = parts[1];
                actualOutput = parts[2];
                resultStatus = parts[3];
            }
        }
        
        // Create a single row for the final summary
        Row dataRow = sheet.createRow(1);
        dataRow.createCell(0).setCellValue(firstProductAmount);
        dataRow.createCell(1).setCellValue(revisedTotal);
        dataRow.createCell(2).setCellValue(expectedOutput);
        dataRow.createCell(3).setCellValue(actualOutput);
        dataRow.createCell(4).setCellValue(resultStatus);
        
        // Auto-size all columns for better readability
        for (int i = 0; i < 5; i++) {
            sheet.autoSizeColumn(i);
        }

        try (FileOutputStream outputStream = new FileOutputStream(filePath)) {
            workbook.write(outputStream);
            System.out.println("Test results successfully written to " + filePath);
        } catch (IOException e) {
            System.err.println("An error occurred while writing to the Excel file: " + e.getMessage());
        } finally {
            try {
                workbook.close();
            } catch (IOException e) {
                System.err.println("An error occurred while closing the workbook: " + e.getMessage());
            }
        }
    }
}