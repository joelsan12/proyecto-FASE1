package com.ug.library.service;

import com.ug.library.dto.BookRequest;
import com.ug.library.dto.BookResponse;
import java.util.List;

public interface BookService {
    List<BookResponse> getAllBooks();
    BookResponse getBookById(Long id);
    BookResponse getBookByIsbn(String isbn);
    List<BookResponse> searchBooks(String query);
    BookResponse createBook(BookRequest request);
    BookResponse updateBook(Long id, BookRequest request);
    void deleteBook(Long id);
}
