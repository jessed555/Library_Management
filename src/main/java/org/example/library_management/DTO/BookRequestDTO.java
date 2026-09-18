package org.example.library_management.DTO;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import org.hibernate.validator.constraints.Range;

import java.security.Timestamp;

@AllArgsConstructor
@Getter
@Setter
public class BookRequestDTO {

    @Size(min = 3, max = 255, message = "size needs to be between 3 and 255 characters")
    @NotBlank(message = "Title cannot be blank")
    String title;
    @Size(min = 3, max = 255, message = "size needs to be between 3 and 255 characters")
    @NotBlank(message = "Author cannot be blank")
    String author;
    @Size(min = 10, max = 13, message = "size needs to be between 10 and 13 characters")
    @NotBlank(message = "Isbn cannot be blank")
    String isbn;
    @Positive
    @Min(value = 1, message ="published year must be greater than 1")
    @Max(value = 2200, message = "published year must be less than 2200")
    int published_year;

}
