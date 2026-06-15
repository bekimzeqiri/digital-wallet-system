package edu.university.wallet.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatGPTEmailValidatorTest {
    private final EmailValidator validator = new EmailValidator();

    @Test
    void acceptsBasicValidEmails() {
        assertTrue(validator.isValid("student@example.com"));
        assertTrue(validator.isValid(" first.last@university.edu "));
        assertTrue(validator.isValid("a@bc.de"));
    }

    @Test
    void rejectsNullBlankShortAndWhitespaceEmails() {
        assertFalse(validator.isValid(null));
        assertFalse(validator.isValid(""));
        assertFalse(validator.isValid("   "));
        assertFalse(validator.isValid("a@b"));
        assertFalse(validator.isValid("name @example.com"));
    }

    @Test
    void rejectsMissingOrRepeatedAtSymbol() {
        assertFalse(validator.isValid("student.example.com"));
        assertFalse(validator.isValid("@example.com"));
        assertFalse(validator.isValid("student@@example.com"));
        assertFalse(validator.isValid("student@example@com"));
    }

    @Test
    void rejectsInvalidDotPlacement() {
        assertFalse(validator.isValid(".student@example.com"));
        assertFalse(validator.isValid("student@example."));
        assertFalse(validator.isValid("student@.com"));
        assertFalse(validator.isValid("student@example"));
    }
}
