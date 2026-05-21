package app.com.thuvienso.dto.response;

import app.com.thuvienso.entity.LoanStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class LoanResponse {
    private Long id;
    private Long userId;
    private String username;
    private String fullName;
    private Long bookId;
    private String bookTitle;
    private String bookAuthor;
    private String bookIsbn;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private LoanStatus status;
    private String note;
    private LocalDateTime createdAt;
}
