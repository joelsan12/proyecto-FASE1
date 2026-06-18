package com.ug.library.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookRequest {

    @NotBlank(message = "El título es obligatorio")
    private String title;

    @NotBlank(message = "El autor es obligatorio")
    private String author;

    @NotBlank(message = "El ISBN es obligatorio")
    @Size(min = 10, max = 20, message = "El ISBN debe tener entre 10 y 20 caracteres")
    private String isbn;

    @NotNull(message = "El año de publicación es obligatorio")
    private Integer publishedYear;

    private String genre;

    @NotNull(message = "El total de copias es obligatorio")
    @Min(value = 1, message = "El total de copias debe ser al menos 1")
    private Integer totalCopies;
}
