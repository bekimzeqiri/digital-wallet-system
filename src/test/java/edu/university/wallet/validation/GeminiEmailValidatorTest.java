package edu.university.wallet.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GeminiEmailValidatorTest {
    private final EmailValidator validator = new EmailValidator();

    @Test
    void shouldReturnTrueForValidEmails() {
        assertTrue(validator.isValid("alice@example.com"));
        assertTrue(validator.isValid("bob.smith@domain.co.uk"));
        assertTrue(validator.isValid("user_name@test.org"));
    }

    @Test
    void shouldReturnFalseForInvalidEmails() {
        assertFalse(validator.isValid(null), "Null should be invalid");
        assertFalse(validator.isValid(""), "Empty string should be invalid");
        assertFalse(validator.isValid("   "), "Blank string should be invalid");
        assertFalse(validator.isValid("alice_at_example.com"), "Missing @ should be invalid");
        assertFalse(validator.isValid("@example.com"), "Missing local part should be invalid");
        assertFalse(validator.isValid("alice@.com"), "Missing domain name should be invalid");
        assertFalse(validator.isValid("alice@domain."), "Trailing dot should be invalid");
        assertFalse(validator.isValid("alice @domain.com"), "Spaces should be invalid");
    }
}
