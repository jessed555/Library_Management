package org.example.library_management.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class LoanRequestDTO {

    @NotNull(message = "book id cannot be blank")
    @Positive(message = "book id must be greater than 0")
    @Schema(example = "1")
    private Long bookId;
}
