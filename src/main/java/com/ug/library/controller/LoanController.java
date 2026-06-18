package com.ug.library.controller;

import com.ug.library.dto.LoanRequest;
import com.ug.library.dto.LoanResponse;
import com.ug.library.entity.LoanStatus;
import com.ug.library.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@Tag(name = "Préstamos", description = "Endpoints para la gestión de préstamos y devoluciones de libros")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    @Operation(summary = "Realizar un préstamo", description = "Registra un préstamo de libro para un usuario. Valida el límite de préstamos del usuario, el stock de copias del libro y actualiza los inventarios.")
    public ResponseEntity<LoanResponse> createLoan(@Valid @RequestBody LoanRequest request) {
        LoanResponse createdLoan = loanService.createLoan(request);
        return new ResponseEntity<>(createdLoan, HttpStatus.CREATED);
    }

    @PostMapping("/{id}/return")
    @Operation(summary = "Registrar devolución de libro", description = "Marca un préstamo activo como devuelto, liberando una copia disponible del libro.")
    public ResponseEntity<LoanResponse> returnBook(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.returnBook(id));
    }

    @GetMapping
    @Operation(summary = "Obtener todos los préstamos", description = "Retorna el historial completo de préstamos registrados.")
    public ResponseEntity<List<LoanResponse>> getAllLoans() {
        return ResponseEntity.ok(loanService.getAllLoans());
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Obtener préstamos por usuario", description = "Retorna el historial de préstamos (activos y devueltos) asociados a un usuario específico.")
    public ResponseEntity<List<LoanResponse>> getLoansByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(loanService.getLoansByUser(userId));
    }

    @GetMapping("/user/{userId}/active")
    @Operation(summary = "Obtener préstamos activos por usuario", description = "Retorna únicamente los préstamos en curso (no devueltos) de un usuario específico.")
    public ResponseEntity<List<LoanResponse>> getActiveLoansByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(loanService.getActiveLoansByUser(userId));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Obtener préstamos por estado", description = "Retorna la lista de préstamos filtrados por su estado (ACTIVE, RETURNED, OVERDUE).")
    public ResponseEntity<List<LoanResponse>> getLoansByStatus(@PathVariable LoanStatus status) {
        return ResponseEntity.ok(loanService.getLoansByStatus(status));
    }
}
