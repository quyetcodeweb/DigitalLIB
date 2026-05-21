package app.com.thuvienso.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookRequest {
    @NotBlank(message = "Tên sách không được để trống")
    @Size(min = 2, max = 255, message = "Tên sách phải từ 2 đến 255 ký tự")
    private String title;

    @NotBlank(message = "Tác giả không được để trống")
    @Size(min = 2, max = 100, message = "Tác giả phải từ 2 đến 100 ký tự")
    private String author;

    @NotBlank(message = "ISBN không được để trống")
    @Size(min = 10, max = 20, message = "ISBN phải từ 10 đến 20 ký tự")
    private String isbn;

    @NotBlank(message = "Nhà xuất bản không được để trống")
    @Size(min = 2, max = 100, message = "Nhà xuất bản phải từ 2 đến 100 ký tự")
    private String publisher;

    @NotNull(message = "Năm xuất bản không được để trống")
    @Min(value = 1000, message = "Năm xuất bản phải lớn hơn 1000")
    @Max(value = 2100, message = "Năm xuất bản không được vượt quá 2100")
    private Integer publishedYear;

    @NotNull(message = "Số lượng không được để trống")
    @Min(value = 0, message = "Số lượng không được âm")
    private Integer quantity;

    @Size(max = 2000, message = "Mô tả không được vượt quá 2000 ký tự")
    private String description;

    private String imageUrl;

    private MultipartFile imageFile;

    @NotNull(message = "Danh mục không được để trống")
    private Long categoryId;
}
