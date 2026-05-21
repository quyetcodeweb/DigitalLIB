package app.com.thuvienso.controller.web;

import app.com.thuvienso.dto.request.ProfileUpdateRequest;
import app.com.thuvienso.entity.User;
import app.com.thuvienso.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileWebController {
    private final UserService userService;

    @GetMapping
    public String profile(Authentication authentication, Model model) {
        User user = userService.getUserByUsername(authentication.getName()).orElseThrow();
        ProfileUpdateRequest request = new ProfileUpdateRequest();
        request.setFullName(user.getFullName());
        request.setEmail(user.getEmail());
        model.addAttribute("profileUpdateRequest", request);
        model.addAttribute("user", user);
        return "profile/edit";
    }

    @PostMapping
    public String updateProfile(@Valid @ModelAttribute ProfileUpdateRequest profileUpdateRequest,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("user", userService.getUserByUsername(authentication.getName()).orElseThrow());
            return "profile/edit";
        }

        try {
            User updated = userService.updateProfile(authentication.getName(), profileUpdateRequest);
            model.addAttribute("user", updated);
            redirectAttributes.addFlashAttribute("message", "Hồ sơ đã được cập nhật");
            return "redirect:/profile";
        } catch (Exception e) {
            model.addAttribute("user", userService.getUserByUsername(authentication.getName()).orElseThrow());
            model.addAttribute("error", e.getMessage());
            return "profile/edit";
        }
    }
}
