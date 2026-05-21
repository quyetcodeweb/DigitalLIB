package app.com.thuvienso.mapper;

import app.com.thuvienso.dto.response.LoanResponse;
import app.com.thuvienso.entity.Loan;
import org.springframework.stereotype.Component;

@Component
public class LoanMapper {
    public LoanResponse toResponse(Loan loan) {
        LoanResponse response = new LoanResponse();
        response.setId(loan.getId());
        response.setUserId(loan.getUser().getId());
        response.setUsername(loan.getUser().getUsername());
        response.setFullName(loan.getUser().getFullName());
        response.setBookId(loan.getBook().getId());
        response.setBookTitle(loan.getBook().getTitle());
        response.setBookAuthor(loan.getBook().getAuthor());
        response.setBookIsbn(loan.getBook().getIsbn());
        response.setBorrowDate(loan.getBorrowDate());
        response.setDueDate(loan.getDueDate());
        response.setReturnDate(loan.getReturnDate());
        response.setStatus(loan.getStatus());
        response.setNote(loan.getNote());
        response.setCreatedAt(loan.getCreatedAt());
        return response;
    }
}
