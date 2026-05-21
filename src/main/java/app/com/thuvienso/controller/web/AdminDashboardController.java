package app.com.thuvienso.controller.web;

import app.com.thuvienso.entity.LoanStatus;
import app.com.thuvienso.repository.BookRepository;
import app.com.thuvienso.repository.CategoryRepository;
import app.com.thuvienso.repository.LoanRepository;
import app.com.thuvienso.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminDashboardController {
    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final LoanRepository loanRepository;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("bookCount", bookRepository.count());
        model.addAttribute("categoryCount", categoryRepository.count());
        model.addAttribute("userCount", userRepository.count());
        model.addAttribute("activeLoanCount", loanRepository.countByStatus(LoanStatus.BORROWED));
        model.addAttribute("pendingLoanCount", loanRepository.countByStatus(LoanStatus.PENDING));
        return "admin/dashboard";
    }
}
