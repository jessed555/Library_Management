package org.example.library_management.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class LoanRequestDTO {
    @NotNull(message = "user id cannot be blank")
    @Positive(message = "user id must be greater than 0")
    private Long user_id;

    @NotNull(message = "book id cannot be blank")
    @Positive(message = "book id must be greater than 0")
    private Long book_id;

}
