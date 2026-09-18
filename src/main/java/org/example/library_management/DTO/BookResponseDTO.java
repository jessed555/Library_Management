package org.example.library_management.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
@Getter
@Setter
@AllArgsConstructor
public class BookResponseDTO {
    Long id;
    String title;
    String author;
    String isbn;
    int publishedYear;
    boolean available;
    LocalDateTime createdAt;

}
