package org.example.library_management.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.example.library_management.Validation.ValidPassword;

@AllArgsConstructor
@Getter
@Setter
public class RegisterRequestDTO {
    @Size(max = 255, message = "Name cannot be longer than 255 characters")
    @NotBlank(message = "Name cannot be blank")
    @Schema(example = "Jane Reader")
    private String name;

    @Size(max = 255, message = "Email cannot be longer than 255 characters")
    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Invalid email format")
    @Schema(example = "jane@example.com")
    private String email;

    @NotNull(message = "password is required")
    @ValidPassword
    @Schema(example = "example-password", minLength = 8, maxLength = 72)
    private String password;
}
