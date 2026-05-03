package javastart.inventory.controller;

import javastart.inventory.dto.UserRegisterRequest;
import javastart.inventory.service.AppUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
// ... existing code ...
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class LoginController {

    private final AppUserService appUserService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("request", new UserRegisterRequest());
        return "register";
    }

    @PostMapping("/register")
    public String register(
            UserRegisterRequest request,
            RedirectAttributes redirectAttributes,
            Model model
    ) {
        try {
            appUserService.register(request);
            redirectAttributes.addAttribute("registered", true);
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("request", request);
            model.addAttribute("errorMessage", e.getMessage());
            return "register";
        }
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }
}