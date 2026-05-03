package javastart.inventory.controller;

import java.io.IOException;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;

import javastart.inventory.domain.Inventory;
import javastart.inventory.service.ExcelService;
import javastart.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;
    private final ExcelService excelService;

    @GetMapping("/inventories")
    public String list(
            @RequestParam(required = false) String itemName,
            @RequestParam(defaultValue = "false") boolean lowStockOnly,
            Model model
    ) {
        List<Inventory> inventories = inventoryService.search(itemName, lowStockOnly);

        int totalQuantity = inventories.stream()
                .mapToInt(inventory -> inventory.getQuantity() == null ? 0 : inventory.getQuantity())
                .sum();

        model.addAttribute("inventories", inventories);
        model.addAttribute("itemName", itemName);
        model.addAttribute("lowStockOnly", lowStockOnly);
        model.addAttribute("totalQuantity", totalQuantity);

        return "inventory/list";
    }

    @GetMapping("/inventories/excel")
    public void downloadExcel(
            @RequestParam(required = false) String itemName,
            @RequestParam(defaultValue = "false") boolean lowStockOnly,
            HttpServletResponse response
    ) throws IOException {
        List<Inventory> inventories = inventoryService.search(itemName, lowStockOnly);

        excelService.downloadInventories(inventories, response);
    }
}