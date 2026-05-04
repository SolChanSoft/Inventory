package javastart.inventory.controller;

import java.math.BigDecimal;
import java.util.List;
import jakarta.validation.Valid;
import javastart.inventory.domain.StockIn;
import javastart.inventory.dto.StockInForm;
import javastart.inventory.service.StockInService;
import javastart.inventory.service.UsageTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.time.LocalDate;
import jakarta.servlet.http.HttpServletResponse;
import javastart.inventory.service.ExcelService;

@Controller
@RequiredArgsConstructor
@RequestMapping("/stock-ins")
public class StockInController {

    private final StockInService stockInService;
    private final UsageTypeService usageTypeService;
    private final ExcelService excelService;

    @GetMapping
    public String list(
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd")
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd")
            LocalDate endDate,

            @RequestParam(required = false)
            Long usageTypeId,

            @RequestParam(required = false)
            String itemName,

            @RequestParam(required = false)
            String supplierName,

            Model model
    ) {
        List<StockIn> stockIns = stockInService.search(startDate, endDate, usageTypeId, itemName, supplierName);

        int totalQuantity = stockIns.stream()
                .mapToInt(stockIn -> stockIn.getQuantity() == null ? 0 : stockIn.getQuantity())
                .sum();

        BigDecimal totalAmount = stockIns.stream()
                .map(stockIn -> {
                    if (stockIn.getUnitPrice() == null || stockIn.getQuantity() == null) {
                        return BigDecimal.ZERO;
                    }
                    return stockIn.getUnitPrice().multiply(BigDecimal.valueOf(stockIn.getQuantity()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("stockIns", stockIns);
        model.addAttribute("totalQuantity", totalQuantity);
        model.addAttribute("totalAmount", totalAmount);

        model.addAttribute("usageTypes", usageTypeService.findActiveUsageTypes());

        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("usageTypeId", usageTypeId);
        model.addAttribute("itemName", itemName);
        model.addAttribute("supplierName", supplierName);

        return "stock-in/list";
    }

    @GetMapping("/new")
    public String form(Model model) {
        StockInForm form = new StockInForm();
        form.setStockInDate(LocalDate.now());
        form.getItems().add(new StockInForm.StockInItemForm());

        model.addAttribute("stockInForm", form);
        model.addAttribute("usageTypes", usageTypeService.findActiveUsageTypes());
        model.addAttribute("formTitle", "입고 등록");
        model.addAttribute("formAction", "/stock-ins");

        return "stock-in/form";
    }

    @PostMapping
    public String save(
            @Valid @ModelAttribute StockInForm stockInForm,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("usageTypes", usageTypeService.findActiveUsageTypes());
            model.addAttribute("formTitle", "입고 등록");
            model.addAttribute("formAction", "/stock-ins");
            return "stock-in/form";
        }

        stockInService.saveAll(stockInForm);
        return "redirect:/stock-ins";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        StockIn stockIn = stockInService.findById(id);

        StockInForm form = new StockInForm();

        if (stockIn.getStockInDate() != null) {
            form.setStockInDate(stockIn.getStockInDate());
        } else {
            form.setStockInDate(LocalDate.now());
        }

        form.setUsageTypeId(stockIn.getUsageType().getId());

        StockInForm.StockInItemForm itemForm = new StockInForm.StockInItemForm();
        itemForm.setItemName(stockIn.getItem().getName());
        itemForm.setSpecification(stockIn.getItem().getSpecification());
        itemForm.setUnitPrice(stockIn.getUnitPrice());
        itemForm.setQuantity(stockIn.getQuantity());
        form.getItems().add(itemForm);

        form.setMemo(stockIn.getMemo());

        if (stockIn.getSupplier() != null) {
            form.setSupplierId(stockIn.getSupplier().getId());
            model.addAttribute("selectedSupplierCompanyName", stockIn.getSupplier().getCompanyName());
            model.addAttribute("selectedSupplierPhone", stockIn.getSupplier().getPhone());
        }

        model.addAttribute("stockInForm", form);
        model.addAttribute("usageTypes", usageTypeService.findActiveUsageTypes());
        model.addAttribute("formTitle", "입고 수정");
        model.addAttribute("formAction", "/stock-ins/" + id + "/edit");

        return "stock-in/form";
    }

    @PostMapping("/{id}/edit")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute StockInForm stockInForm,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("usageTypes", usageTypeService.findActiveUsageTypes());
            model.addAttribute("formTitle", "입고 수정");
            model.addAttribute("formAction", "/stock-ins/" + id + "/edit");
            return "stock-in/form";
        }

        stockInService.update(id, stockInForm);
        return "redirect:/stock-ins";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        stockInService.delete(id);
        return "redirect:/stock-ins";
    }

    @GetMapping("/excel")
    public void downloadExcel(
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd")
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd")
            LocalDate endDate,

            @RequestParam(required = false)
            Long usageTypeId,

            @RequestParam(required = false)
            String itemName,

            @RequestParam(required = false)
            String supplierName,

            HttpServletResponse response
    ) throws IOException {
        List<StockIn> stockIns = stockInService.search(
                startDate,
                endDate,
                usageTypeId,
                itemName,
                supplierName
        );

        excelService.downloadStockIns(stockIns, response);
    }
}