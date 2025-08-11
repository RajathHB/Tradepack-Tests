package utils;

import org.apache.poi.ss.usermodel.*;
import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;

public class ExcelReader {

    public static class TradeData {
        public String scripName;
        public String target;
        public String stopLoss;

        public TradeData(String scripName, String target, String stopLoss) {
            this.scripName = scripName;
            this.target = target;
            this.stopLoss = stopLoss;
        }
    }

    public static List<TradeData> getTradeData(String filePath) {
        List<TradeData> tradeDataList = new ArrayList<>();
        FileInputStream file = null;
        Workbook workbook = null;

        try {
            file = new FileInputStream(new File(filePath));
            workbook = WorkbookFactory.create(file);
            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) { // skip header row
                Row row = sheet.getRow(i);

                if (row == null || row.getCell(0) == null) {
                    continue; // Skip empty rows
                }

                String scripName = getCellValueAsString(row.getCell(0)).trim();
                String target = getCellValueAsString(row.getCell(1)).trim();
                String stopLoss = getCellValueAsString(row.getCell(2)).trim();

                tradeDataList.add(new TradeData(scripName, target, stopLoss));
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (workbook != null) workbook.close();
                if (file != null) file.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return tradeDataList;
    }

    private static String getCellValueAsString(Cell cell) {
        if (cell == null) return "";

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf((int) cell.getNumericCellValue()); // Removing decimals
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
                return "";
            default:
                return "";
        }
    }
}
