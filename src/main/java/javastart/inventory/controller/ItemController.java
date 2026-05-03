package javastart.inventory.controller;

import javastart.inventory.domain.Item;
import javastart.inventory.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/items")
public class ItemController {

    private final ItemService itemService;

    /**
     * 입고 등록 화면에서 사용하는 품목 검색 API
     */
    @GetMapping("/search")
    @ResponseBody
    public List<Item> searchApi(@RequestParam String keyword) {
        return itemService.searchByName(keyword);
    }

    /**
     * 품목 관리 목록 화면
     */
    @GetMapping
    public String list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String specification,
            @RequestParam(required = false) String activeStatus,
            Model model
    ) {
        Boolean active = null;

        if ("ACTIVE".equals(activeStatus)) {
            active = true;
        } else if ("INACTIVE".equals(activeStatus)) {
            active = false;
        }

        List<Item> items = itemService.search(name, specification, active);

        model.addAttribute("items", items);
        model.addAttribute("name", name);
        model.addAttribute("specification", specification);
        model.addAttribute("activeStatus", activeStatus);

        return "item/list";
    }

    /**
     * 품목 수정 화면
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Item item = itemService.findById(id);

        model.addAttribute("item", item);
        model.addAttribute("errorMessage", null);

        return "item/form";
    }

    /**
     * 품목 수정 저장
     */
    @PostMapping("/{id}/edit")
    public String update(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam(required = false) String specification,
            @RequestParam(defaultValue = "false") boolean active,
            Model model
    ) {
        try {
            itemService.update(id, name, specification, active);
        } catch (IllegalArgumentException e) {
            Item item = itemService.findById(id);
            item.setName(name);
            item.setSpecification(specification);
            item.setActive(active);

            model.addAttribute("item", item);
            model.addAttribute("errorMessage", e.getMessage());

            return "item/form";
        }

        return "redirect:/items";
    }

    /**
     * 미사용 처리
     */
    @PostMapping("/{id}/inactive")
    public String inactive(@PathVariable Long id) {
        itemService.changeActive(id, false);
        return "redirect:/items";
    }

    /**
     * 사용 처리
     */
    @PostMapping("/{id}/active")
    public String active(@PathVariable Long id) {
        itemService.changeActive(id, true);
        return "redirect:/items";
    }
}