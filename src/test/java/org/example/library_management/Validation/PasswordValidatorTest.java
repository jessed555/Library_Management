package org.example.library_management.Validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class PasswordValidatorTest {

    private final PasswordValidator validator = new PasswordValidator();

    @Test
    void acceptsLengthsFrom8To72() {
        assertTrue(validator.isValid("a".repeat(8), null));
        assertTrue(validator.isValid("a".repeat(72), null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "a", "1234567", "          "})
    void rejectsShortOrBlank(String password) {
        assertFalse(validator.isValid(password, null));
    }

    @Test
    void rejectsMoreThan72Bytes() {
        assertFalse(validator.isValid("a".repeat(73), null));
        // 40 characters, but 80 bytes in UTF-8
        assertFalse(validator.isValid("é".repeat(40), null));
    }

    @Test
    void nullIsLeftToNotNull() {
        assertTrue(validator.isValid(null, null));
    }
}
