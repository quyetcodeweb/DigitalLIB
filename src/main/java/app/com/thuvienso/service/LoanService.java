package app.com.thuvienso.service;

import app.com.thuvienso.dto.request.LoanRequest;
import app.com.thuvienso.dto.response.LoanResponse;
import app.com.thuvienso.entity.LoanStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LoanService {
    LoanResponse borrowBook(Long bookId, String username);

    LoanResponse createLoan(LoanRequest request);

    LoanResponse approveLoan(Long loanId);

    LoanResponse rejectLoan(Long loanId);

    LoanResponse returnLoan(Long loanId);

    Page<LoanResponse> getMyLoans(String username, Pageable pageable);

    Page<LoanResponse> searchLoans(String keyword, LoanStatus status, Pageable pageable);

    void refreshOverdueLoans();
}
