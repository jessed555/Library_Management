package org.example.library_management.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.example.library_management.Validation.ValidPassword;

/** Every field is optional: a field that is not sent (null) is left unchanged. */
@AllArgsConstructor
@Getter
@Setter
public class UpdateProfilePatchDTO {

    @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
    @Pattern(regexp = "(?s).*\\S.*", message = "Name cannot be blank")
    private String name;

    @Size(min = 3, max = 255, message = "Email must be between 3 and 255 characters")
    @Email(message = "Invalid email format")
    private String email;

    /** The new password. */
    @ValidPassword
    private String password;

    /** Only needed when changing the password. */
    private String currentPassword;
}
