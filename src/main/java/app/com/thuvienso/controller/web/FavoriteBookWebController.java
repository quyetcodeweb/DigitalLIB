package app.com.thuvienso.controller.web;

import app.com.thuvienso.service.FavoriteBookService;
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
@RequestMapping("/favorites")
@RequiredArgsConstructor
public class FavoriteBookWebController {
    private final FavoriteBookService favoriteBookService;

    @GetMapping
    public String myFavorites(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            Authentication authentication,
            Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        model.addAttribute("books", favoriteBookService.getMyFavorites(authentication.getName(), pageable));
        return "favorites/list";
    }

    @PostMapping("/{bookId}")
    public String addFavorite(@PathVariable Long bookId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        favoriteBookService.addFavorite(authentication.getName(), bookId);
        redirectAttributes.addFlashAttribute("message", "Đã thêm sách vào danh sách yêu thích");
        return "redirect:/books/" + bookId;
    }

    @PostMapping("/{bookId}/remove")
    public String removeFavorite(@PathVariable Long bookId,
            @RequestParam(defaultValue = "/favorites") String redirectTo,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        favoriteBookService.removeFavorite(authentication.getName(), bookId);
        redirectAttributes.addFlashAttribute("message", "Đã bỏ sách khỏi danh sách yêu thích");
        return "redirect:" + redirectTo;
    }
}
