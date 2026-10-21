package org.example.library_management.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class RegisterRequestDTO {
    @Size(min = 1,max = 255,message = "size must be between 1 and 255 characters")
    @NotBlank(message = "Name cannot be blank")
    private String name;
    @Size(min = 1,max = 255,message = "size must be between 1 and 255 characters")
    @NotBlank(message = "Email cannot be blank")
    private String email;
    @Size(min = 1,max = 255,message = "size must be between 1 and 255 characters")
    @NotBlank(message = "password cannot be blank")
    private String password;
}
