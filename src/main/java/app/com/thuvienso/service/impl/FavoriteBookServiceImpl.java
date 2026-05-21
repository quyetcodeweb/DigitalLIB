package app.com.thuvienso.service.impl;

import app.com.thuvienso.dto.response.BookResponse;
import app.com.thuvienso.entity.Book;
import app.com.thuvienso.entity.FavoriteBook;
import app.com.thuvienso.entity.User;
import app.com.thuvienso.exception.ResourceNotFoundException;
import app.com.thuvienso.mapper.BookMapper;
import app.com.thuvienso.repository.BookRepository;
import app.com.thuvienso.repository.FavoriteBookRepository;
import app.com.thuvienso.repository.UserRepository;
import app.com.thuvienso.service.FavoriteBookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class FavoriteBookServiceImpl implements FavoriteBookService {
    private final FavoriteBookRepository favoriteBookRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<BookResponse> getMyFavorites(String username, Pageable pageable) {
        return favoriteBookRepository.findByUserUsernameOrderByCreatedAtDesc(username, pageable)
                .map(FavoriteBook::getBook)
                .map(bookMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isFavorite(String username, Long bookId) {
        return favoriteBookRepository.existsByUserUsernameAndBookId(username, bookId);
    }

    @Override
    public void addFavorite(String username, Long bookId) {
        if (favoriteBookRepository.existsByUserUsernameAndBookId(username, bookId)) {
            return;
        }
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản"));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách"));
        FavoriteBook favorite = new FavoriteBook();
        favorite.setUser(user);
        favorite.setBook(book);
        favoriteBookRepository.save(favorite);
    }

    @Override
    public void removeFavorite(String username, Long bookId) {
        favoriteBookRepository.findByUserUsernameAndBookId(username, bookId)
                .ifPresent(favoriteBookRepository::delete);
    }
}
