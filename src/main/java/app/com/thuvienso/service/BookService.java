package app.com.thuvienso.service;

import app.com.thuvienso.dto.request.BookRequest;
import app.com.thuvienso.dto.request.BookSearchRequest;
import app.com.thuvienso.dto.response.BookResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BookService {
    // CRUD Operations
    BookResponse createBook(BookRequest request);

    BookResponse getBookById(Long id);

    Page<BookResponse> getAllBooks(Pageable pageable);

    BookResponse updateBook(Long id, BookRequest request);

    void deleteBook(Long id);

    // Search and Filter
    Page<BookResponse> searchBooks(String keyword, Pageable pageable);

    Page<BookResponse> searchBooksInCategory(Long categoryId, String keyword, Pageable pageable);

    Page<BookResponse> getBooksByCategory(Long categoryId, Pageable pageable);

    List<BookResponse> getBooksByAuthor(String author);

    BookResponse getBookByIsbn(String isbn);

    List<BookResponse> getFeaturedBooks(int limit);

    Page<BookResponse> advancedSearch(BookSearchRequest request, Pageable pageable);
}
