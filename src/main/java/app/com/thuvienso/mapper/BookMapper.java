package app.com.thuvienso.mapper;

import app.com.thuvienso.dto.request.BookRequest;
import app.com.thuvienso.dto.response.BookResponse;
import app.com.thuvienso.entity.Book;
import app.com.thuvienso.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {
    public BookResponse toResponse(Book book) {
        if (book == null) {
            return null;
        }

        BookResponse response = new BookResponse();
        response.setId(book.getId());
        response.setTitle(book.getTitle());
        response.setAuthor(book.getAuthor());
        response.setIsbn(book.getIsbn());
        response.setPublisher(book.getPublisher());
        response.setPublishedYear(book.getPublishedYear());
        response.setQuantity(book.getQuantity());
        response.setDescription(book.getDescription());
        response.setImageUrl(book.getImageUrl());
        response.setCategoryId(book.getCategory().getId());
        response.setCategoryName(book.getCategory().getName());
        response.setCreatedAt(book.getCreatedAt());
        response.setUpdatedAt(book.getUpdatedAt());

        return response;
    }

    public Book toEntity(BookRequest request, Category category) {
        if (request == null || category == null) {
            return null;
        }

        Book book = new Book();
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setPublisher(request.getPublisher());
        book.setPublishedYear(request.getPublishedYear());
        book.setQuantity(request.getQuantity());
        book.setDescription(request.getDescription());
        book.setImageUrl(request.getImageUrl());
        book.setCategory(category);

        return book;
    }

    public void updateEntity(BookRequest request, Book book, Category category) {
        if (request == null || book == null || category == null) {
            return;
        }

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setPublisher(request.getPublisher());
        book.setPublishedYear(request.getPublishedYear());
        book.setQuantity(request.getQuantity());
        book.setDescription(request.getDescription());
        book.setImageUrl(request.getImageUrl());
        book.setCategory(category);
    }
}
