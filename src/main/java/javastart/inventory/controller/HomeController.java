package javastart.inventory.controller;

import javastart.inventory.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final DashboardService dashboardService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("todayStockInCount", dashboardService.getTodayStockInCount());
        model.addAttribute("todayStockOutCount", dashboardService.getTodayStockOutCount());
        model.addAttribute("totalItemCount", dashboardService.getTotalItemCount());
        model.addAttribute("lowStockItemCount", dashboardService.getLowStockItemCount());
        model.addAttribute("totalInventoryQuantity", dashboardService.getTotalInventoryQuantity());

        model.addAttribute("recentStockIns", dashboardService.getRecentStockIns());
        model.addAttribute("recentStockOuts", dashboardService.getRecentStockOuts());
        model.addAttribute("lowStockInventories", dashboardService.getLowStockInventories());

        return "home";
    }
}