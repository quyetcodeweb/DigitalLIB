package app.com.thuvienso.controller.web;

import app.com.thuvienso.dto.request.CategoryRequest;
import app.com.thuvienso.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryWebController {
    private final CategoryService categoryService;

    @GetMapping
    public String listCategories(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        return "categories/manage";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("categoryRequest", new CategoryRequest());
        return "categories/form";
    }

    @PostMapping("/create")
    public String createCategory(@Valid @ModelAttribute CategoryRequest categoryRequest,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "categories/form";
        }

        try {
            categoryService.createCategory(categoryRequest);
            redirectAttributes.addFlashAttribute("message", "Thêm danh mục thành công");
            return "redirect:/admin/categories";
        } catch (Exception e) {
            bindingResult.reject("error", e.getMessage());
            return "categories/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("category", categoryService.getCategoryById(id));
        return "categories/form-edit";
    }

    @PostMapping("/edit/{id}")
    public String updateCategory(@PathVariable Long id,
            @Valid @ModelAttribute CategoryRequest categoryRequest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("category", categoryService.getCategoryById(id));
            return "categories/form-edit";
        }

        try {
            categoryService.updateCategory(id, categoryRequest);
            redirectAttributes.addFlashAttribute("message", "Cập nhật danh mục thành công");
            return "redirect:/admin/categories";
        } catch (Exception e) {
            bindingResult.reject("error", e.getMessage());
            model.addAttribute("category", categoryService.getCategoryById(id));
            return "categories/form-edit";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteCategory(id);
            redirectAttributes.addFlashAttribute("message", "Xóa danh mục thành công");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/categories";
    }
}