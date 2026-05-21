package app.com.thuvienso.repository;

import app.com.thuvienso.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    // Search by title
    Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    // Search by author
    List<Book> findByAuthorContainingIgnoreCase(String author);

    // Search by category
    Page<Book> findByCategoryId(Long categoryId, Pageable pageable);

    List<Book> findByCategoryId(Long categoryId);

    // Search by ISBN
    Optional<Book> findByIsbn(String isbn);

    // Advanced search using JPQL
    @Query("SELECT b FROM Book b WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(b.isbn) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(b.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Book> searchBooks(@Param("keyword") String keyword, Pageable pageable);

    // Find books by category and keyword
    @Query("SELECT b FROM Book b WHERE b.category.id = :categoryId " +
            "AND (LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(b.isbn) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Book> searchBooksInCategory(@Param("categoryId") Long categoryId,
            @Param("keyword") String keyword,
            Pageable pageable);

    @Query("""
            SELECT b FROM Book b
            WHERE (:keyword IS NULL OR :keyword = ''
                OR LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(b.isbn) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(b.publisher) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(b.description) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:categoryId IS NULL OR b.category.id = :categoryId)
              AND (:author IS NULL OR :author = '' OR LOWER(b.author) LIKE LOWER(CONCAT('%', :author, '%')))
              AND (:publisher IS NULL OR :publisher = '' OR LOWER(b.publisher) LIKE LOWER(CONCAT('%', :publisher, '%')))
              AND (:isbn IS NULL OR :isbn = '' OR LOWER(b.isbn) LIKE LOWER(CONCAT('%', :isbn, '%')))
              AND (:yearFrom IS NULL OR b.publishedYear >= :yearFrom)
              AND (:yearTo IS NULL OR b.publishedYear <= :yearTo)
              AND (:availableOnly = false OR b.quantity > 0)
            """)
    Page<Book> advancedSearch(@Param("keyword") String keyword,
            @Param("categoryId") Long categoryId,
            @Param("author") String author,
            @Param("publisher") String publisher,
            @Param("isbn") String isbn,
            @Param("yearFrom") Integer yearFrom,
            @Param("yearTo") Integer yearTo,
            @Param("availableOnly") boolean availableOnly,
            Pageable pageable);

    @Query("""
            SELECT b FROM Book b
            LEFT JOIN Loan l ON l.book = b
            GROUP BY b
            ORDER BY COUNT(l.id) DESC, b.createdAt DESC
            """)
    List<Book> findFeaturedBooks(Pageable pageable);
}
