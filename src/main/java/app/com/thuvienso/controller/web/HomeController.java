package app.com.thuvienso.controller.web;

import app.com.thuvienso.service.BookService;
import app.com.thuvienso.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping({ "/", "/home" })
@RequiredArgsConstructor
public class HomeController {
    private final BookService bookService;
    private final CategoryService categoryService;

    @GetMapping
    public String home(Model model) {
        Pageable pageable = PageRequest.of(0, 8);
        model.addAttribute("books", bookService.getAllBooks(pageable));
        model.addAttribute("featuredBooks", bookService.getFeaturedBooks(4));
        model.addAttribute("categories", categoryService.getAllCategories());
        return "home";
    }
}
