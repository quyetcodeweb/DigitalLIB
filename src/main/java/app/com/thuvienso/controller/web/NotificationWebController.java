package app.com.thuvienso.controller.web;

import app.com.thuvienso.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationWebController {
    private final NotificationService notificationService;

    @GetMapping
    public String notifications(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication,
            Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        model.addAttribute("notifications", notificationService.getMyNotifications(authentication.getName(), pageable));
        return "notifications/list";
    }

    @PostMapping("/read-all")
    public String markAllRead(Authentication authentication, RedirectAttributes redirectAttributes) {
        notificationService.markAllRead(authentication.getName());
        redirectAttributes.addFlashAttribute("message", "Đã đánh dấu tất cả thông báo là đã đọc");
        return "redirect:/notifications";
    }
}
