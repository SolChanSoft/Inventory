package javastart.inventory.controller;

import jakarta.validation.Valid;
import javastart.inventory.domain.StockOut;
import javastart.inventory.dto.StockOutForm;
import javastart.inventory.service.ItemService;
import javastart.inventory.service.StockOutService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import javastart.inventory.service.ExcelService;

@Controller
@RequiredArgsConstructor
@RequestMapping("/stock-outs")
public class StockOutController {

    private final StockOutService stockOutService;
    private final ItemService itemService;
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
            String itemName,

            @RequestParam(required = false)
            String destination,

            Model model
    ) {
        List<StockOut> stockOuts = stockOutService.search(startDate, endDate, itemName, destination);

        int totalQuantity = stockOuts.stream()
                .mapToInt(stockOut -> stockOut.getQuantity() == null ? 0 : stockOut.getQuantity())
                .sum();

        model.addAttribute("stockOuts", stockOuts);
        model.addAttribute("totalQuantity", totalQuantity);

        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("itemName", itemName);
        model.addAttribute("destination", destination);

        return "stock-out/list";
    }

    @GetMapping("/new")
    public String form(Model model) {
        StockOutForm form = new StockOutForm();
        form.setStockOutDate(LocalDate.now());
        form.getItems().add(new StockOutForm.StockOutItemForm());

        model.addAttribute("stockOutForm", form);
        model.addAttribute("items", itemService.findActiveItems());
        model.addAttribute("formTitle", "출고 등록");
        model.addAttribute("formAction", "/stock-outs");

        return "stock-out/form";
    }

    @PostMapping
    public String save(
            @Valid @ModelAttribute StockOutForm stockOutForm,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("items", itemService.findActiveItems());
            model.addAttribute("formTitle", "출고 등록");
            model.addAttribute("formAction", "/stock-outs");
            return "stock-out/form";
        }

        try {
            stockOutService.saveAll(stockOutForm);
        } catch (IllegalArgumentException e) {
            model.addAttribute("items", itemService.findActiveItems());
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("formTitle", "출고 등록");
            model.addAttribute("formAction", "/stock-outs");
            return "stock-out/form";
        }

        return "redirect:/stock-outs";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) { // 출고 수정화면, 수정저장, 삭제기능 추가
        StockOut stockOut = stockOutService.findById(id);

        StockOutForm form = new StockOutForm();

        if (stockOut.getStockOutDate() != null) {
            form.setStockOutDate(stockOut.getStockOutDate());
        } else {
            form.setStockOutDate(LocalDate.now());
        }

        StockOutForm.StockOutItemForm itemForm = new StockOutForm.StockOutItemForm();
        itemForm.setItemId(stockOut.getItem().getId());
        itemForm.setQuantity(stockOut.getQuantity());
        itemForm.setUnitPrice(stockOut.getUnitPrice());
        form.getItems().add(itemForm);

        form.setDestination(stockOut.getDestination());
        form.setMemo(stockOut.getMemo());

        model.addAttribute("stockOutForm", form);
        model.addAttribute("items", itemService.findActiveItems());
        model.addAttribute("formTitle", "출고 수정");
        model.addAttribute("formAction", "/stock-outs/" + id + "/edit");

        return "stock-out/form";
    }

    @PostMapping("/{id}/edit")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute StockOutForm stockOutForm,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("items", itemService.findActiveItems());
            model.addAttribute("formTitle", "출고 수정");
            model.addAttribute("formAction", "/stock-outs/" + id + "/edit");
            return "stock-out/form";
        }

        try {
            stockOutService.update(id, stockOutForm);
        } catch (IllegalArgumentException e) {
            model.addAttribute("items", itemService.findActiveItems());
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("formTitle", "출고 수정");
            model.addAttribute("formAction", "/stock-outs/" + id + "/edit");
            return "stock-out/form";
        }

        return "redirect:/stock-outs";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        stockOutService.delete(id);
        return "redirect:/stock-outs";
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
            String itemName,

            @RequestParam(required = false)
            String destination,

            HttpServletResponse response
    ) throws IOException {
        List<StockOut> stockOuts = stockOutService.search(
                startDate,
                endDate,
                itemName,
                destination
        );

        excelService.downloadStockOuts(stockOuts, response);
    }
}