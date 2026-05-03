package javastart.inventory.controller;

import javastart.inventory.domain.AppUser;
import javastart.inventory.domain.Role;
import javastart.inventory.dto.UserRegisterRequest;
import javastart.inventory.dto.UserUpdateRequest;
import javastart.inventory.service.AppUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
// ... existing code ...
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class UserAdminController {

    private final AppUserService appUserService;

    @GetMapping("/admin/users")
    public String list(Model model) {
        model.addAttribute("users", appUserService.findAll());
        return "admin/user-list";
    }

    @GetMapping("/admin/users/new")
    public String createForm(Model model) {
        model.addAttribute("request", new UserRegisterRequest());
        model.addAttribute("roles", Role.values());
        return "admin/user-form";
    }

    @PostMapping("/admin/users")
    public String create(
            UserRegisterRequest request,
            Role role,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            appUserService.createByAdmin(request, role);
            redirectAttributes.addFlashAttribute("successMessage", "사용자가 등록되었습니다.");
            return "redirect:/admin/users";
        } catch (IllegalArgumentException e) {
            model.addAttribute("request", request);
            model.addAttribute("roles", Role.values());
            model.addAttribute("errorMessage", e.getMessage());
            return "admin/user-form";
        }
    }

    @GetMapping("/admin/users/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        AppUser user = appUserService.findById(id);

        UserUpdateRequest request = new UserUpdateRequest();
        request.setDisplayName(user.getDisplayName());
        request.setRole(user.getRole());
        request.setActive(user.isActive());

        model.addAttribute("user", user);
        model.addAttribute("request", request);
        model.addAttribute("roles", Role.values());

        return "admin/user-edit-form";
    }

    @PostMapping("/admin/users/{id}/edit")
    public String update(
            @PathVariable Long id,
            UserUpdateRequest request,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            appUserService.update(id, request);
            redirectAttributes.addFlashAttribute("successMessage", "사용자 정보가 수정되었습니다.");
            return "redirect:/admin/users";
        } catch (IllegalArgumentException e) {
            model.addAttribute("user", appUserService.findById(id));
            model.addAttribute("request", request);
            model.addAttribute("roles", Role.values());
            model.addAttribute("errorMessage", e.getMessage());
            return "admin/user-edit-form";
        }
    }
}