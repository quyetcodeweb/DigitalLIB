package app.com.thuvienso.controller.web;

import app.com.thuvienso.dto.request.BookSearchRequest;
import app.com.thuvienso.service.BookService;
import app.com.thuvienso.service.CategoryService;
import app.com.thuvienso.service.FavoriteBookService;
import app.com.thuvienso.service.LoanService;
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
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookWebController {
    private final BookService bookService;
    private final CategoryService categoryService;
    private final LoanService loanService;
    private final FavoriteBookService favoriteBookService;

    @GetMapping
    public String listBooks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @ModelAttribute("searchRequest") BookSearchRequest searchRequest,
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "ASC") Sort.Direction direction,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        model.addAttribute("books", bookService.advancedSearch(searchRequest, pageable));
        model.addAttribute("featuredBooks", bookService.getFeaturedBooks(4));
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);

        return "books/list";
    }

    @GetMapping("/{id}")
    public String viewBook(@PathVariable Long id, Authentication authentication, Model model) {
        model.addAttribute("book", bookService.getBookById(id));
        model.addAttribute("featuredBooks", bookService.getFeaturedBooks(4));
        model.addAttribute("isFavorite", authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())
                && favoriteBookService.isFavorite(authentication.getName(), id));
        return "books/detail";
    }

    @PostMapping("/{id}/borrow")
    public String borrowBook(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            loanService.borrowBook(id, authentication.getName());
            redirectAttributes.addFlashAttribute("message", "Đã gửi yêu cầu mượn. Vui lòng chờ admin xác nhận.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/books/" + id;
    }
}
