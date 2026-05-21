package app.com.thuvienso.controller.web;

import app.com.thuvienso.dto.request.BookRequest;
import app.com.thuvienso.dto.response.BookResponse;
import app.com.thuvienso.service.BookService;
import app.com.thuvienso.service.CategoryService;
import app.com.thuvienso.service.FileStorageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/books")
@RequiredArgsConstructor
public class AdminBookWebController {
    private final BookService bookService;
    private final CategoryService categoryService;
    private final FileStorageService fileStorageService;

    @GetMapping
    public String listBooks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") Sort.Direction direction,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        model.addAttribute("books", bookService.getAllBooks(pageable));
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);

        return "books/manage";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("bookRequest", new BookRequest());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "books/form";
    }

    @PostMapping("/create")
    public String createBook(@Valid @ModelAttribute BookRequest bookRequest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bookRequest.getImageFile() == null || bookRequest.getImageFile().isEmpty()) {
            bindingResult.rejectValue("imageFile", "imageFile.required", "Vui lòng chọn ảnh bìa sách");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            return "books/form";
        }

        try {
            bookRequest.setImageUrl(fileStorageService.storeBookCover(bookRequest.getImageFile()));
            bookService.createBook(bookRequest);
            redirectAttributes.addFlashAttribute("message", "Thêm sách thành công");
            return "redirect:/admin/books";
        } catch (Exception e) {
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("error", e.getMessage());
            return "books/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("book", bookService.getBookById(id));
        model.addAttribute("categories", categoryService.getAllCategories());
        return "books/form-edit";
    }

    @PostMapping("/edit/{id}")
    public String updateBook(@PathVariable Long id,
            @Valid @ModelAttribute BookRequest bookRequest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("book", bookService.getBookById(id));
            model.addAttribute("categories", categoryService.getAllCategories());
            return "books/form-edit";
        }

        try {
            BookResponse currentBook = bookService.getBookById(id);
            if (bookRequest.getImageFile() != null && !bookRequest.getImageFile().isEmpty()) {
                bookRequest.setImageUrl(fileStorageService.storeBookCover(bookRequest.getImageFile()));
            } else {
                bookRequest.setImageUrl(currentBook.getImageUrl());
            }
            bookService.updateBook(id, bookRequest);
            redirectAttributes.addFlashAttribute("message", "Cập nhật sách thành công");
            return "redirect:/admin/books";
        } catch (Exception e) {
            model.addAttribute("book", bookService.getBookById(id));
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("error", e.getMessage());
            return "books/form-edit";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteBook(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bookService.deleteBook(id);
            redirectAttributes.addFlashAttribute("message", "Xóa sách thành công");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/books";
    }
}
