package com.ug.library.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookResponse {
    private Long id;
    private String title;
    private String author;
    private String isbn;
    private Integer publishedYear;
    private String genre;
    private Integer totalCopies;
    private Integer availableCopies;
    private LocalDateTime createdAt;
}
