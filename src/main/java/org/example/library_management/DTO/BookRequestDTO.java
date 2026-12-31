package org.example.library_management.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class BookRequestDTO {

    @Size(min = 3, max = 255, message = "size needs to be between 3 and 255 characters")
    @NotBlank(message = "Title cannot be blank")
    @Schema(example = "The Hobbit")
    private String title;
    @Size(min = 3, max = 255, message = "size needs to be between 3 and 255 characters")
    @NotBlank(message = "Author cannot be blank")
    @Schema(example = "J.R.R. Tolkien")
    private String author;
    @Size(min = 10, max = 13, message = "size needs to be between 10 and 13 characters")
    @NotBlank(message = "Isbn cannot be blank")
    @Schema(example = "9780547928227")
    private String isbn;
    @Min(value = 1, message = "published year must be at least 1")
    @Max(value = 2200, message = "published year must be at most 2200")
    @Schema(example = "1937")
    private int publishedYear;
}
