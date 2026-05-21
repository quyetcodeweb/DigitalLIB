package app.com.thuvienso.service;

import app.com.thuvienso.dto.response.BookResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FavoriteBookService {
    Page<BookResponse> getMyFavorites(String username, Pageable pageable);

    boolean isFavorite(String username, Long bookId);

    void addFavorite(String username, Long bookId);

    void removeFavorite(String username, Long bookId);
}
