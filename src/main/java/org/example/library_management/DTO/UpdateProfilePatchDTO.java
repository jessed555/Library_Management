package org.example.library_management.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class UpdateProfilePatchDTO{

        @Size(min = 8, message = "Password must be at least 8 characters")
        private String password;

        @Email(message = "Invalid email format")
        private String email;

        @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
        private String name;
}
