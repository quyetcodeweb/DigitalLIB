package app.com.thuvienso.controller.web;

import app.com.thuvienso.dto.request.LoanRequest;
import app.com.thuvienso.entity.LoanStatus;
import app.com.thuvienso.repository.UserRepository;
import app.com.thuvienso.service.BookService;
import app.com.thuvienso.service.LoanService;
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

import java.time.LocalDate;

@Controller
@RequestMapping("/admin/loans")
@RequiredArgsConstructor
public class AdminLoanWebController {
    private final LoanService loanService;
    private final BookService bookService;
    private final UserRepository userRepository;

    @GetMapping
    public String listLoans(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) LoanStatus status,
            Model model) {
        loanService.refreshOverdueLoans();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        model.addAttribute("loans", loanService.searchLoans(keyword, status, pageable));
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        model.addAttribute("statuses", LoanStatus.values());
        return "loans/manage";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        LoanRequest request = new LoanRequest();
        request.setDueDate(LocalDate.now().plusDays(14));
        model.addAttribute("loanRequest", request);
        model.addAttribute("users", userRepository.findAll(Sort.by("fullName")));
        model.addAttribute("books", bookService.getAllBooks(PageRequest.of(0, 500, Sort.by("title"))).getContent());
        return "loans/form";
    }

    @PostMapping("/create")
    public String createLoan(@Valid @ModelAttribute LoanRequest loanRequest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("users", userRepository.findAll(Sort.by("fullName")));
            model.addAttribute("books", bookService.getAllBooks(PageRequest.of(0, 500, Sort.by("title"))).getContent());
            return "loans/form";
        }

        try {
            loanService.createLoan(loanRequest);
            redirectAttributes.addFlashAttribute("message", "Tạo phiếu mượn thành công");
            return "redirect:/admin/loans";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("users", userRepository.findAll(Sort.by("fullName")));
            model.addAttribute("books", bookService.getAllBooks(PageRequest.of(0, 500, Sort.by("title"))).getContent());
            return "loans/form";
        }
    }

    @PostMapping("/{id}/approve")
    public String approveLoan(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            loanService.approveLoan(id);
            redirectAttributes.addFlashAttribute("message", "Đã duyệt yêu cầu mượn sách");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/loans";
    }

    @PostMapping("/{id}/reject")
    public String rejectLoan(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            loanService.rejectLoan(id);
            redirectAttributes.addFlashAttribute("message", "Đã từ chối yêu cầu mượn sách");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/loans";
    }

    @PostMapping("/{id}/return")
    public String returnLoan(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            loanService.returnLoan(id);
            redirectAttributes.addFlashAttribute("message", "Đã ghi nhận trả sách");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/loans";
    }
}
