package app.com.thuvienso.service.impl;

import app.com.thuvienso.dto.request.BookRequest;
import app.com.thuvienso.dto.request.BookSearchRequest;
import app.com.thuvienso.dto.response.BookResponse;
import app.com.thuvienso.entity.Book;
import app.com.thuvienso.entity.Category;
import app.com.thuvienso.entity.LoanStatus;
import app.com.thuvienso.exception.BadRequestException;
import app.com.thuvienso.exception.ResourceNotFoundException;
import app.com.thuvienso.mapper.BookMapper;
import app.com.thuvienso.repository.BookRepository;
import app.com.thuvienso.repository.CategoryRepository;
import app.com.thuvienso.repository.LoanRepository;
import app.com.thuvienso.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class BookServiceImpl implements BookService {
    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final LoanRepository loanRepository;
    private final BookMapper bookMapper;

    @Override
    public BookResponse createBook(BookRequest request) {
        // Check if ISBN already exists
        if (bookRepository.findByIsbn(request.getIsbn()).isPresent()) {
            throw new BadRequestException("ISBN đã tồn tại");
        }

        // Get category
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Danh mục không tồn tại"));

        // Create book
        Book book = bookMapper.toEntity(request, category);
        Book savedBook = bookRepository.save(book);

        return bookMapper.toResponse(savedBook);
    }

    @Override
    @Transactional(readOnly = true)
    public BookResponse getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với id: " + id));
        return bookMapper.toResponse(book);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookResponse> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable)
                .map(bookMapper::toResponse);
    }

    @Override
    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với id: " + id));

        // Check if ISBN already exists and is different from current book
        if (!book.getIsbn().equals(request.getIsbn()) &&
                bookRepository.findByIsbn(request.getIsbn()).isPresent()) {
            throw new BadRequestException("ISBN đã tồn tại");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Danh mục không tồn tại"));

        bookMapper.updateEntity(request, book, category);
        Book updatedBook = bookRepository.save(book);

        return bookMapper.toResponse(updatedBook);
    }

    @Override
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với id: " + id));
        if (loanRepository.countByBookIdAndStatus(id, LoanStatus.BORROWED) > 0
                || loanRepository.countByBookIdAndStatus(id, LoanStatus.OVERDUE) > 0) {
            throw new BadRequestException("Không thể xóa sách đang có phiếu mượn chưa trả");
        }
        bookRepository.delete(book);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookResponse> searchBooks(String keyword, Pageable pageable) {
        return bookRepository.searchBooks(keyword, pageable)
                .map(bookMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookResponse> searchBooksInCategory(Long categoryId, String keyword, Pageable pageable) {
        return bookRepository.searchBooksInCategory(categoryId, keyword, pageable)
                .map(bookMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookResponse> getBooksByCategory(Long categoryId, Pageable pageable) {
        return bookRepository.findByCategoryId(categoryId, pageable)
                .map(bookMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookResponse> getBooksByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author).stream()
                .map(bookMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public BookResponse getBookByIsbn(String isbn) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với ISBN: " + isbn));
        return bookMapper.toResponse(book);
    }
    @Override
    @Transactional(readOnly = true)
    public List<BookResponse> getFeaturedBooks(int limit) {
        return bookRepository.findFeaturedBooks(org.springframework.data.domain.PageRequest.of(0, limit)).stream()
                .map(bookMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookResponse> advancedSearch(BookSearchRequest request, Pageable pageable) {
        boolean availableOnly = Boolean.TRUE.equals(request.getAvailableOnly());
        return bookRepository.advancedSearch(
                request.getKeyword(),
                request.getCategoryId(),
                request.getAuthor(),
                request.getPublisher(),
                request.getIsbn(),
                request.getYearFrom(),
                request.getYearTo(),
                availableOnly,
                pageable).map(bookMapper::toResponse);
    }
}
