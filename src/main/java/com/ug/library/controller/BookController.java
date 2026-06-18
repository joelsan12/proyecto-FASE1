package com.ug.library.controller;

import com.ug.library.dto.BookRequest;
import com.ug.library.dto.BookResponse;
import com.ug.library.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@Tag(name = "Libros", description = "Endpoints para la administración y búsqueda de libros")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    @Operation(summary = "Obtener todos los libros", description = "Retorna una lista completa de los libros registrados en la biblioteca.")
    public ResponseEntity<List<BookResponse>> getAllBooks() {
        return ResponseEntity.ok(bookService.getAllBooks());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener libro por ID", description = "Busca y retorna un libro específico por su identificador único.")
    public ResponseEntity<BookResponse> getBookById(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBookById(id));
    }

    @GetMapping("/isbn/{isbn}")
    @Operation(summary = "Obtener libro por ISBN", description = "Busca y retorna un libro específico por su código ISBN único.")
    public ResponseEntity<BookResponse> getBookByIsbn(@PathVariable String isbn) {
        return ResponseEntity.ok(bookService.getBookByIsbn(isbn));
    }

    @GetMapping("/search")
    @Operation(summary = "Buscar libros", description = "Busca libros cuyo título, autor o ISBN contengan el término de búsqueda proporcionado (insensible a mayúsculas/minúsculas).")
    public ResponseEntity<List<BookResponse>> searchBooks(@RequestParam String query) {
        return ResponseEntity.ok(bookService.searchBooks(query));
    }

    @PostMapping
    @Operation(summary = "Registrar un nuevo libro", description = "Registra un nuevo libro en el sistema. El ISBN debe ser único.")
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody BookRequest request) {
        BookResponse createdBook = bookService.createBook(request);
        return new ResponseEntity<>(createdBook, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un libro existente", description = "Modifica los datos de un libro registrado. No se puede reducir el total de copias por debajo de las que están prestadas.")
    public ResponseEntity<BookResponse> updateBook(
            @PathVariable Long id, 
            @Valid @RequestBody BookRequest request) {
        return ResponseEntity.ok(bookService.updateBook(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un libro", description = "Elimina físicamente un libro si no tiene préstamos activos asociados.")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }
}
