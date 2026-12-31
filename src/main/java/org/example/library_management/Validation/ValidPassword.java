package org.example.library_management.Validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** At least 8 characters, not blank, and at most 72 bytes. Null is allowed: add @NotNull if it is required. */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PasswordValidator.class)
public @interface ValidPassword {
    String message() default "password must be between 8 and 72 characters";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
