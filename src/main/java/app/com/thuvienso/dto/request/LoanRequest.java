package app.com.thuvienso.dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class LoanRequest {
    @NotNull(message = "Vui lòng chọn độc giả")
    private Long userId;

    @NotNull(message = "Vui lòng chọn sách")
    private Long bookId;

    @NotNull(message = "Vui lòng chọn hạn trả")
    @FutureOrPresent(message = "Hạn trả phải là hôm nay hoặc một ngày trong tương lai")
    private LocalDate dueDate;

    private String note;
}
