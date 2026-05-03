package javastart.inventory.controller;

import javastart.inventory.dto.PasswordChangeRequest;
import javastart.inventory.service.AppUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class AccountController {

    private final AppUserService appUserService;

    @GetMapping("/account/password")
    public String passwordForm(Model model) {
        model.addAttribute("request", new PasswordChangeRequest());
        return "account/password";
    }

    @PostMapping("/account/password")
    public String changePassword(
            PasswordChangeRequest request,
            Authentication authentication,
            Model model
    ) {
        try {
            appUserService.changePassword(authentication.getName(), request);
            model.addAttribute("request", new PasswordChangeRequest());
            model.addAttribute("successMessage", "비밀번호가 변경되었습니다.");
            return "account/password";
        } catch (IllegalArgumentException e) {
            model.addAttribute("request", request);
            model.addAttribute("errorMessage", e.getMessage());
            return "account/password";
        }
    }
}