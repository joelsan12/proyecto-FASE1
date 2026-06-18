package com.ug.library.service;

import com.ug.library.dto.LoanRequest;
import com.ug.library.dto.LoanResponse;
import com.ug.library.entity.Book;
import com.ug.library.entity.Loan;
import com.ug.library.entity.LoanStatus;
import com.ug.library.entity.User;
import com.ug.library.exception.BadRequestException;
import com.ug.library.exception.ResourceNotFoundException;
import com.ug.library.repository.BookRepository;
import com.ug.library.repository.LoanRepository;
import com.ug.library.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    public LoanServiceImpl(LoanRepository loanRepository, UserRepository userRepository, BookRepository bookRepository) {
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
    }

    @Override
    @Transactional
    public LoanResponse createLoan(LoanRequest request) {
        // 1. Validate User
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + request.getUserId()));

        if (!user.getIsActive()) {
            throw new BadRequestException("El usuario '" + user.getUsername() + "' está inactivo y no puede realizar préstamos.");
        }

        // 2. Validate Book
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado con ID: " + request.getBookId()));

        // **Regla de Negocio 1**: Bloquear si el usuario alcanza su límite activo
        long activeLoans = loanRepository.countByUserAndStatus(user, LoanStatus.ACTIVE);
        if (activeLoans >= user.getMaxLoans()) {
            throw new BadRequestException("El usuario '" + user.getUsername() + 
                    "' ha alcanzado su límite de préstamos activos (" + user.getMaxLoans() + ").");
        }

        // **Regla de Negocio 2**: Bloquear si no hay copias disponibles
        if (book.getAvailableCopies() <= 0) {
            throw new BadRequestException("No hay copias disponibles para el libro: '" + book.getTitle() + "'.");
        }

        // **Regla de Negocio 3**: Reducción de 1 en availableCopies
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        // **Regla de Negocio 4**: Registro automático de préstamo con fecha y devolución a 14 días
        LocalDate loanDate = LocalDate.now();
        LocalDate returnDate = loanDate.plusDays(14);

        Loan loan = Loan.builder()
                .user(user)
                .book(book)
                .loanDate(loanDate)
                .returnDate(returnDate)
                .status(LoanStatus.ACTIVE)
                .build();

        Loan savedLoan = loanRepository.save(loan);
        return mapToResponse(savedLoan);
    }

    @Override
    @Transactional
    public LoanResponse returnBook(Long loanId) {
        // Find the active loan
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Préstamo no encontrado con ID: " + loanId));

        if (loan.getStatus() != LoanStatus.ACTIVE) {
            throw new BadRequestException("El préstamo con ID " + loanId + " ya fue devuelto o no está activo (Estado: " + loan.getStatus() + ").");
        }

        // **Regla de Negocio 3**: Aumento de 1 en availableCopies al devolverlo
        Book book = loan.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        // Actualizar datos del préstamo
        loan.setReturnedAt(LocalDate.now());
        loan.setStatus(LoanStatus.RETURNED);

        Loan updatedLoan = loanRepository.save(loan);
        return mapToResponse(updatedLoan);
    }

    @Override
    public List<LoanResponse> getAllLoans() {
        return loanRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<LoanResponse> getLoansByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + userId));
        return loanRepository.findByUser(user).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<LoanResponse> getActiveLoansByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + userId));
        return loanRepository.findByUserAndStatus(user, LoanStatus.ACTIVE).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<LoanResponse> getLoansByStatus(LoanStatus status) {
        return loanRepository.findByStatus(status).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Mapping helper methods
    private LoanResponse mapToResponse(Loan loan) {
        return LoanResponse.builder()
                .id(loan.getId())
                .userId(loan.getUser().getId())
                .username(loan.getUser().getUsername())
                .bookId(loan.getBook().getId())
                .bookTitle(loan.getBook().getTitle())
                .loanDate(loan.getLoanDate())
                .returnDate(loan.getReturnDate())
                .returnedAt(loan.getReturnedAt())
                .status(loan.getStatus())
                .build();
    }
}
