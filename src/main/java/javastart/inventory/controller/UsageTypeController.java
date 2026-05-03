package javastart.inventory.controller;

import javastart.inventory.domain.UsageType;
import javastart.inventory.service.UsageTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/usage-types")
public class UsageTypeController {

    private final UsageTypeService usageTypeService;

    @GetMapping
    public String list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String activeStatus,
            Model model
    ) {
        Boolean active = null;

        if ("ACTIVE".equals(activeStatus)) {
            active = true;
        } else if ("INACTIVE".equals(activeStatus)) {
            active = false;
        }

        List<UsageType> usageTypes = usageTypeService.search(name, active);

        model.addAttribute("usageTypes", usageTypes);
        model.addAttribute("name", name);
        model.addAttribute("activeStatus", activeStatus);

        return "usage-type/list";
    }

    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("name", "");
        return "usage-type/form";
    }

    @PostMapping
    public String save(
            @RequestParam String name,
            Model model
    ) {
        try {
            usageTypeService.save(name);
        } catch (IllegalArgumentException e) {
            model.addAttribute("name", name);
            model.addAttribute("errorMessage", e.getMessage());
            return "usage-type/form";
        }

        return "redirect:/usage-types";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        UsageType usageType = usageTypeService.findById(id);

        model.addAttribute("usageType", usageType);
        model.addAttribute("errorMessage", null);

        return "usage-type/edit-form";
    }

    @PostMapping("/{id}/edit")
    public String update(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam(defaultValue = "false") boolean active,
            Model model
    ) {
        try {
            usageTypeService.update(id, name, active);
        } catch (IllegalArgumentException e) {
            UsageType usageType = usageTypeService.findById(id);
            usageType.setName(name);
            usageType.setActive(active);

            model.addAttribute("usageType", usageType);
            model.addAttribute("errorMessage", e.getMessage());

            return "usage-type/edit-form";
        }

        return "redirect:/usage-types";
    }

    @PostMapping("/{id}/inactive")
    public String inactive(@PathVariable Long id) {
        usageTypeService.changeActive(id, false);
        return "redirect:/usage-types";
    }

    @PostMapping("/{id}/active")
    public String active(@PathVariable Long id) {
        usageTypeService.changeActive(id, true);
        return "redirect:/usage-types";
    }
}