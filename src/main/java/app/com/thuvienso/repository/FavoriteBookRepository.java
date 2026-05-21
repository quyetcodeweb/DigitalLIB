package app.com.thuvienso.repository;

import app.com.thuvienso.entity.FavoriteBook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FavoriteBookRepository extends JpaRepository<FavoriteBook, Long> {
    Page<FavoriteBook> findByUserUsernameOrderByCreatedAtDesc(String username, Pageable pageable);

    Optional<FavoriteBook> findByUserUsernameAndBookId(String username, Long bookId);

    boolean existsByUserUsernameAndBookId(String username, Long bookId);

    long countByBookId(Long bookId);
}
