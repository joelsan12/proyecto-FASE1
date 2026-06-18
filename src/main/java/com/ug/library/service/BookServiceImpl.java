package com.ug.library.service;

import com.ug.library.dto.BookRequest;
import com.ug.library.dto.BookResponse;
import com.ug.library.entity.Book;
import com.ug.library.entity.LoanStatus;
import com.ug.library.exception.BadRequestException;
import com.ug.library.exception.ResourceNotFoundException;
import com.ug.library.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public BookResponse getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado con ID: " + id));
        return mapToResponse(book);
    }

    @Override
    public BookResponse getBookByIsbn(String isbn) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado con ISBN: " + isbn));
        return mapToResponse(book);
    }

    @Override
    public List<BookResponse> searchBooks(String query) {
        return bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrIsbnContaining(query, query, query)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public BookResponse createBook(BookRequest request) {
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BadRequestException("Ya existe un libro registrado con el ISBN: " + request.getIsbn());
        }

        Book book = mapToEntity(request);
        Book savedBook = bookRepository.save(book);
        return mapToResponse(savedBook);
    }

    @Override
    @Transactional
    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado con ID: " + id));

        // Check unique ISBN if it's changing
        if (!book.getIsbn().equals(request.getIsbn()) && bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BadRequestException("Ya existe otro libro registrado con el ISBN: " + request.getIsbn());
        }

        // Handle totalCopies update and recalculate availableCopies
        int totalCopiesDiff = request.getTotalCopies() - book.getTotalCopies();
        int newAvailableCopies = book.getAvailableCopies() + totalCopiesDiff;

        if (newAvailableCopies < 0) {
            throw new BadRequestException("No se puede reducir el total de copias a " + request.getTotalCopies() + 
                    " porque hay " + (book.getTotalCopies() - book.getAvailableCopies()) + " copias actualmente en préstamo.");
        }

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setPublishedYear(request.getPublishedYear());
        book.setGenre(request.getGenre());
        book.setTotalCopies(request.getTotalCopies());
        book.setAvailableCopies(newAvailableCopies);

        Book updatedBook = bookRepository.save(book);
        return mapToResponse(updatedBook);
    }

    @Override
    @Transactional
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado con ID: " + id));

        // Validate if there are active loans
        boolean hasActiveLoans = book.getLoans().stream()
                .anyMatch(loan -> loan.getStatus() == LoanStatus.ACTIVE);

        if (hasActiveLoans) {
            throw new BadRequestException("No se puede eliminar el libro porque tiene préstamos activos pendientes.");
        }

        bookRepository.delete(book);
    }

    // Mapping helper methods
    private BookResponse mapToResponse(Book book) {
        return BookResponse.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .isbn(book.getIsbn())
                .publishedYear(book.getPublishedYear())
                .genre(book.getGenre())
                .totalCopies(book.getTotalCopies())
                .availableCopies(book.getAvailableCopies())
                .createdAt(book.getCreatedAt())
                .build();
    }

    private Book mapToEntity(BookRequest request) {
        return Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .isbn(request.getIsbn())
                .publishedYear(request.getPublishedYear())
                .genre(request.getGenre())
                .totalCopies(request.getTotalCopies())
                .availableCopies(request.getTotalCopies()) // Initially, available copies = total copies
                .build();
    }
}
