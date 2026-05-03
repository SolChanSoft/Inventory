package javastart.inventory.controller;

import jakarta.servlet.http.HttpServletResponse;
import javastart.inventory.dto.StockHistoryRow;
import javastart.inventory.service.ExcelService;
import javastart.inventory.service.StockHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class StockHistoryController { // 입출고 이력 통합 화면용 콘트롤러

    private final StockHistoryService stockHistoryService;
    private final ExcelService excelService;

    @GetMapping("/stock-histories")
    public String list(
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd")
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd")
            LocalDate endDate,

            @RequestParam(required = false)
            String itemName,

            @RequestParam(defaultValue = "ALL")
            String historyType,

            Model model
    ) {
        List<StockHistoryRow> histories = stockHistoryService.search(
                startDate,
                endDate,
                itemName,
                historyType
        );

        int stockInQuantity = histories.stream()
                .filter(row -> "입고".equals(row.getType()))
                .mapToInt(row -> row.getQuantity() == null ? 0 : row.getQuantity())
                .sum();

        int stockOutQuantity = histories.stream()
                .filter(row -> "출고".equals(row.getType()))
                .mapToInt(row -> row.getQuantity() == null ? 0 : Math.abs(row.getQuantity()))
                .sum();

        int balanceQuantity = stockInQuantity - stockOutQuantity;

        model.addAttribute("histories", histories);
        model.addAttribute("stockInQuantity", stockInQuantity);
        model.addAttribute("stockOutQuantity", stockOutQuantity);
        model.addAttribute("balanceQuantity", balanceQuantity);

        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("itemName", itemName);
        model.addAttribute("historyType", historyType);

        return "stock-history/list";
    }

    @GetMapping("/stock-histories/excel")
    public void downloadExcel(
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd")
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd")
            LocalDate endDate,

            @RequestParam(required = false)
            String itemName,

            @RequestParam(defaultValue = "ALL")
            String historyType,

            HttpServletResponse response
    ) throws IOException {
        List<StockHistoryRow> histories = stockHistoryService.search(
                startDate,
                endDate,
                itemName,
                historyType
        );

        excelService.downloadStockHistories(histories, response);
    }
}