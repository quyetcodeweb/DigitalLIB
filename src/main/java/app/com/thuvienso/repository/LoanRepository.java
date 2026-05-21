package app.com.thuvienso.repository;

import app.com.thuvienso.entity.Loan;
import app.com.thuvienso.entity.LoanStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    Page<Loan> findByUserUsernameOrderByCreatedAtDesc(String username, Pageable pageable);

    long countByBookIdAndStatus(Long bookId, LoanStatus status);

    long countByStatus(LoanStatus status);

    @Query("""
            SELECT l FROM Loan l
            WHERE (:status IS NULL OR l.status = :status)
              AND (:keyword IS NULL OR :keyword = ''
                OR LOWER(l.user.username) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(l.user.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(l.book.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(l.book.isbn) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Loan> searchLoans(@Param("keyword") String keyword, @Param("status") LoanStatus status, Pageable pageable);

    List<Loan> findByStatus(LoanStatus status);
}
