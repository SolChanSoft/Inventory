package javastart.inventory.controller;

import javastart.inventory.domain.Supplier;
import javastart.inventory.service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/suppliers")
public class SupplierController {

    private final SupplierService supplierService;

    @GetMapping
    public String list(
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String activeStatus,
            Model model
    ) {
        Boolean active = null;

        if ("ACTIVE".equals(activeStatus)) {
            active = true;
        } else if ("INACTIVE".equals(activeStatus)) {
            active = false;
        }

        List<Supplier> suppliers = supplierService.search(companyName, phone, active);

        model.addAttribute("suppliers", suppliers);
        model.addAttribute("companyName", companyName);
        model.addAttribute("phone", phone);
        model.addAttribute("activeStatus", activeStatus);

        return "supplier/list";
    }

    @GetMapping("/new")
    public String form(
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) String returnUrl,
            Model model
    ) {
        model.addAttribute("companyName", companyName);
        model.addAttribute("returnUrl", returnUrl);
        return "supplier/form";
    }

    @PostMapping
    public String save(
            @RequestParam String companyName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String memo,
            @RequestParam(required = false) String returnUrl,
            Model model
    ) {
        try {
            supplierService.save(companyName, phone, address, memo);
        } catch (IllegalArgumentException e) {
            model.addAttribute("companyName", companyName);
            model.addAttribute("phone", phone);
            model.addAttribute("address", address);
            model.addAttribute("memo", memo);
            model.addAttribute("returnUrl", returnUrl);
            model.addAttribute("errorMessage", e.getMessage());
            return "supplier/form";
        }

        if (returnUrl != null && !returnUrl.isBlank()) {
            return "redirect:" + returnUrl;
        }

        return "redirect:/suppliers";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Supplier supplier = supplierService.findById(id);

        model.addAttribute("supplier", supplier);
        model.addAttribute("errorMessage", null);

        return "supplier/edit-form";
    }

    @PostMapping("/{id}/edit")
    public String update(
            @PathVariable Long id,
            @RequestParam String companyName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String memo,
            @RequestParam(defaultValue = "false") boolean active,
            Model model
    ) {
        try {
            supplierService.update(id, companyName, phone, address, memo, active);
        } catch (IllegalArgumentException e) {
            Supplier supplier = supplierService.findById(id);
            supplier.setCompanyName(companyName);
            supplier.setPhone(phone);
            supplier.setAddress(address);
            supplier.setMemo(memo);
            supplier.setActive(active);

            model.addAttribute("supplier", supplier);
            model.addAttribute("errorMessage", e.getMessage());

            return "supplier/edit-form";
        }

        return "redirect:/suppliers";
    }

    @PostMapping("/{id}/inactive")
    public String inactive(@PathVariable Long id) {
        supplierService.changeActive(id, false);
        return "redirect:/suppliers";
    }

    @PostMapping("/{id}/active")
    public String active(@PathVariable Long id) {
        supplierService.changeActive(id, true);
        return "redirect:/suppliers";
    }

    @GetMapping("/search")
    @ResponseBody
    public List<Supplier> search(@RequestParam String keyword) {
        return supplierService.searchByCompanyName(keyword);
    }
}