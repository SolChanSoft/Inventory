package javastart.inventory.service;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import javastart.inventory.domain.Inventory;
import javastart.inventory.domain.StockIn;
import javastart.inventory.domain.StockOut;
import javastart.inventory.dto.StockHistoryRow;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExcelService {

    public void downloadStockIns(List<StockIn> stockIns, HttpServletResponse response) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("입고목록");

        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle numberStyle = createNumberStyle(workbook);
        CellStyle dateStyle = createDateStyle(workbook);

        int rowIndex = 0;

        Row titleRow = sheet.createRow(rowIndex++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("입고 목록");
        titleCell.setCellStyle(createTitleStyle(workbook));

        rowIndex++;

        Row headerRow = sheet.createRow(rowIndex++);
        String[] headers = {
                "번호", "입고일자", "용도", "품명", "규격",
                "단가", "수량", "금액", "구입처", "연락처", "메모"
        };

        createHeader(headerRow, headers, headerStyle);

        int no = 1;
        int totalQuantity = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (StockIn stockIn : stockIns) {
            Row row = sheet.createRow(rowIndex++);

            BigDecimal unitPrice = stockIn.getUnitPrice() == null ? BigDecimal.ZERO : stockIn.getUnitPrice();
            int quantity = stockIn.getQuantity() == null ? 0 : stockIn.getQuantity();
            BigDecimal amount = unitPrice.multiply(BigDecimal.valueOf(quantity));

            totalQuantity += quantity;
            totalAmount = totalAmount.add(amount);

            createNumberCell(row, 0, no++, numberStyle);
            createDateCell(row, 1, stockIn.getStockInDate(), dateStyle);
            createTextCell(row, 2, stockIn.getUsageType() != null ? stockIn.getUsageType().getName() : "");
            createTextCell(row, 3, stockIn.getItem() != null ? stockIn.getItem().getName() : stockIn.getItemName());
            createTextCell(row, 4, stockIn.getItem() != null ? stockIn.getItem().getSpecification() : stockIn.getSpecification());
            createNumberCell(row, 5, unitPrice.doubleValue(), numberStyle);
            createNumberCell(row, 6, quantity, numberStyle);
            createNumberCell(row, 7, amount.doubleValue(), numberStyle);
            createTextCell(row, 8, stockIn.getSupplier() != null ? stockIn.getSupplier().getCompanyName() : "");
            createTextCell(row, 9, stockIn.getSupplier() != null ? stockIn.getSupplier().getPhone() : "");
            createTextCell(row, 10, stockIn.getMemo());
        }

        rowIndex++;

        Row totalRow = sheet.createRow(rowIndex);
        createTextCell(totalRow, 0, "합계");
        createNumberCell(totalRow, 6, totalQuantity, numberStyle);
        createNumberCell(totalRow, 7, totalAmount.doubleValue(), numberStyle);

        autoSizeColumns(sheet, headers.length);

        writeWorkbook(response, workbook, "입고목록.xlsx");
    }

    public void downloadStockOuts(List<StockOut> stockOuts, HttpServletResponse response) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("출고목록");

        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle numberStyle = createNumberStyle(workbook);
        CellStyle dateStyle = createDateStyle(workbook);

        int rowIndex = 0;

        Row titleRow = sheet.createRow(rowIndex++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("출고 목록");
        titleCell.setCellStyle(createTitleStyle(workbook));

        rowIndex++;

        Row headerRow = sheet.createRow(rowIndex++);
        String[] headers = {
                "번호", "출고일자", "품명", "규격", "수량", "출고처/사용처", "메모"
        };

        createHeader(headerRow, headers, headerStyle);

        int no = 1;
        int totalQuantity = 0;

        for (StockOut stockOut : stockOuts) {
            Row row = sheet.createRow(rowIndex++);

            int quantity = stockOut.getQuantity() == null ? 0 : stockOut.getQuantity();
            totalQuantity += quantity;

            createNumberCell(row, 0, no++, numberStyle);
            createDateCell(row, 1, stockOut.getStockOutDate(), dateStyle);
            createTextCell(row, 2, stockOut.getItem() != null ? stockOut.getItem().getName() : "");
            createTextCell(row, 3, stockOut.getItem() != null ? stockOut.getItem().getSpecification() : "");
            createNumberCell(row, 4, quantity, numberStyle);
            createTextCell(row, 5, stockOut.getDestination());
            createTextCell(row, 6, stockOut.getMemo());
        }

        rowIndex++;

        Row totalRow = sheet.createRow(rowIndex);
        createTextCell(totalRow, 0, "합계");
        createNumberCell(totalRow, 4, totalQuantity, numberStyle);

        autoSizeColumns(sheet, headers.length);

        writeWorkbook(response, workbook, "출고목록.xlsx");
    }

    public void downloadInventories(List<Inventory> inventories, HttpServletResponse response) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("현재재고");

        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle numberStyle = createNumberStyle(workbook);

        int rowIndex = 0;

        Row titleRow = sheet.createRow(rowIndex++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("현재 재고");
        titleCell.setCellStyle(createTitleStyle(workbook));

        rowIndex++;

        Row headerRow = sheet.createRow(rowIndex++);
        String[] headers = {
                "번호", "품명", "규격", "현재 수량", "상태"
        };

        createHeader(headerRow, headers, headerStyle);

        int no = 1;
        int totalQuantity = 0;

        for (Inventory inventory : inventories) {
            Row row = sheet.createRow(rowIndex++);

            int quantity = inventory.getQuantity() == null ? 0 : inventory.getQuantity();
            totalQuantity += quantity;

            createNumberCell(row, 0, no++, numberStyle);
            createTextCell(row, 1, inventory.getItem() != null ? inventory.getItem().getName() : "");
            createTextCell(row, 2, inventory.getItem() != null ? inventory.getItem().getSpecification() : "");
            createNumberCell(row, 3, quantity, numberStyle);
            createTextCell(row, 4, getInventoryStatus(quantity));
        }

        rowIndex++;

        Row totalRow = sheet.createRow(rowIndex);
        createTextCell(totalRow, 0, "합계");
        createNumberCell(totalRow, 3, totalQuantity, numberStyle);

        autoSizeColumns(sheet, headers.length);

        writeWorkbook(response, workbook, "현재재고.xlsx");
    }

    public void downloadStockHistories(List<StockHistoryRow> histories, HttpServletResponse response) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("입출고이력");

        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle numberStyle = createNumberStyle(workbook);
        CellStyle dateStyle = createDateStyle(workbook);

        int rowIndex = 0;

        Row titleRow = sheet.createRow(rowIndex++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("입출고 이력");
        titleCell.setCellStyle(createTitleStyle(workbook));

        rowIndex++;

        Row headerRow = sheet.createRow(rowIndex++);
        String[] headers = {
                "번호", "일자", "구분", "품명", "규격", "수량", "구입처/사용처", "메모"
        };

        createHeader(headerRow, headers, headerStyle);

        int no = 1;
        int stockInQuantity = 0;
        int stockOutQuantity = 0;

        for (StockHistoryRow history : histories) {
            Row row = sheet.createRow(rowIndex++);

            int quantity = history.getQuantity() == null ? 0 : history.getQuantity();

            if ("입고".equals(history.getType())) {
                stockInQuantity += quantity;
            } else if ("출고".equals(history.getType())) {
                stockOutQuantity += Math.abs(quantity);
            }

            createNumberCell(row, 0, no++, numberStyle);
            createDateCell(row, 1, history.getDate(), dateStyle);
            createTextCell(row, 2, history.getType());
            createTextCell(row, 3, history.getItemName());
            createTextCell(row, 4, history.getSpecification());
            createNumberCell(row, 5, quantity, numberStyle);
            createTextCell(row, 6, history.getPartnerName());
            createTextCell(row, 7, history.getMemo());
        }

        rowIndex++;

        Row totalRow = sheet.createRow(rowIndex);
        createTextCell(totalRow, 0, "합계");
        createTextCell(totalRow, 2, "총 입고");
        createNumberCell(totalRow, 3, stockInQuantity, numberStyle);
        createTextCell(totalRow, 4, "총 출고");
        createNumberCell(totalRow, 5, stockOutQuantity, numberStyle);

        autoSizeColumns(sheet, headers.length);

        writeWorkbook(response, workbook, "입출고이력.xlsx");
    }

    private void createHeader(Row row, String[] headers, CellStyle headerStyle) {
        for (int i = 0; i < headers.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
    }

    private void createTextCell(Row row, int columnIndex, String value) {
        Cell cell = row.createCell(columnIndex);
        cell.setCellValue(value == null ? "" : value);
    }

    private void createNumberCell(Row row, int columnIndex, int value, CellStyle style) {
        Cell cell = row.createCell(columnIndex);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private void createNumberCell(Row row, int columnIndex, double value, CellStyle style) {
        Cell cell = row.createCell(columnIndex);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private void createDateCell(Row row, int columnIndex, LocalDate date, CellStyle style) {
        Cell cell = row.createCell(columnIndex);

        if (date != null) {
            cell.setCellValue(date);
            cell.setCellStyle(style);
        }
    }

    private String getInventoryStatus(int quantity) {
        if (quantity == 0) {
            return "재고 없음";
        }

        if (quantity <= 5) {
            return "재고 부족";
        }

        return "정상";
    }

    private CellStyle createTitleStyle(Workbook workbook) {
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 16);

        CellStyle style = workbook.createCellStyle();
        style.setFont(font);

        return style;
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());

        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.BLUE_GREY.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);

        return style;
    }

    private CellStyle createNumberStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        DataFormat dataFormat = workbook.createDataFormat();
        style.setDataFormat(dataFormat.getFormat("#,##0"));

        return style;
    }

    private CellStyle createDateStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        DataFormat dataFormat = workbook.createDataFormat();
        style.setDataFormat(dataFormat.getFormat("yyyy-mm-dd"));

        return style;
    }

    private void autoSizeColumns(Sheet sheet, int columnCount) {
        for (int i = 0; i < columnCount; i++) {
            sheet.autoSizeColumn(i);
            sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 1000);
        }
    }

    private void writeWorkbook(
            HttpServletResponse response,
            Workbook workbook,
            String fileName
    ) throws IOException {
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename*=UTF-8''" + encodedFileName
        );

        try (ServletOutputStream outputStream = response.getOutputStream()) {
            workbook.write(outputStream);
            outputStream.flush();
        } finally {
            workbook.close();
        }
    }
}