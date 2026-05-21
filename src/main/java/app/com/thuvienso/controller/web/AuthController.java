package app.com.thuvienso.controller.web;

import app.com.thuvienso.dto.request.RegisterRequest;
import app.com.thuvienso.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;

    @GetMapping({ "/login", "/auth/login" })
    public String showLoginPage() {
        return "auth/login";
    }

    @GetMapping({ "/register", "/auth/register" })
    public String showRegisterPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register";
    }

    @PostMapping({ "/register", "/auth/register" })
    public String registerUser(@Valid @ModelAttribute RegisterRequest registerRequest,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        try {
            if (userService.existsByUsername(registerRequest.getUsername())) {
                bindingResult.rejectValue("username", "error.username", "Ten dang nhap da ton tai");
                return "auth/register";
            }

            if (userService.existsByEmail(registerRequest.getEmail())) {
                bindingResult.rejectValue("email", "error.email", "Email da ton tai");
                return "auth/register";
            }

            userService.registerUser(registerRequest);
            redirectAttributes.addFlashAttribute("message", "Dang ky thanh cong! Vui long dang nhap.");
            return "redirect:/login";
        } catch (Exception e) {
            bindingResult.reject("error.general", e.getMessage());
            return "auth/register";
        }
    }

    @GetMapping({ "/access-denied", "/auth/access-denied" })
    public String accessDenied() {
        return "auth/access-denied";
    }
}
