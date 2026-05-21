package app.com.thuvienso.dto.request;

import lombok.Data;

@Data
public class BookSearchRequest {
    private String keyword;
    private Long categoryId;
    private String author;
    private String publisher;
    private String isbn;
    private Integer yearFrom;
    private Integer yearTo;
    private Boolean availableOnly = false;
}
