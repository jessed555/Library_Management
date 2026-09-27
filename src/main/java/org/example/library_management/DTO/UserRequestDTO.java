package org.example.library_management.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;

import lombok.Setter;


@AllArgsConstructor
@Getter
@Setter

public class UserRequestDTO {
    @Size(min = 2,max = 50,message = "name must be between 2 and 50 characters")
    @NotNull
    private String name;
    @Size(min = 10,max = 50,message = "Email must be between 10 and 50 characters")
    @NotNull
    @Email
    private String email;
    @Size(min = 5,max = 50,message = "password must be between 5 and 50 characters")
    @NotNull
    private String password;
}
