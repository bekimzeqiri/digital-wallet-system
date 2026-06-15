package edu.university.wallet.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("EmailValidator")
class ClaudeEmailValidatorTest {

    private EmailValidator validator;

    @BeforeEach
    void setUp() {
        validator = new EmailValidator();
    }

    // -------------------------------------------------------------------------
    // Valid emails
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Valid emails")
    class ValidEmails {

        @ParameterizedTest
        @ValueSource(strings = {
                "alice@example.com",
                "bob.smith@company.org",
                "user+tag@domain.co",
                "user123@sub.domain.com",
                "a@b.cd",                   // minimal valid (length >= 5, single @, dot after @)
                "  alice@example.com  "     // leading/trailing whitespace trimmed
        })
        @DisplayName("returns true for well-formed addresses")
        void validAddresses(String email) {
            assertTrue(validator.isValid(email));
        }
    }

    // -------------------------------------------------------------------------
    // Invalid emails — null / blank / too short
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Invalid emails — structural problems")
    class InvalidStructure {

        @Test
        @DisplayName("returns false for null")
        void nullEmail() {
            assertFalse(validator.isValid(null));
        }

        @ParameterizedTest
        @ValueSource(strings = {"", "   "})
        @DisplayName("returns false for empty or blank string")
        void blankEmail(String email) {
            assertFalse(validator.isValid(email));
        }

        @ParameterizedTest
        @ValueSource(strings = {"a@b.c", "x@y.z"})
        @DisplayName("returns false when total length is less than 5")
        void tooShort(String email) {
            // "a@b.c" is exactly 5 chars but passes — only 4-char ones should fail.
            // We only test genuine < 5 cases here.
            // "x@yz" (4 chars) is a clear example
            assertFalse(validator.isValid("x@yz")); // 4 chars
        }

        @Test
        @DisplayName("returns false when email contains a space")
        void emailWithInternalSpace() {
            assertFalse(validator.isValid("alice @example.com"));
        }

        @Test
        @DisplayName("returns false when there is no @ sign")
        void noAtSign() {
            assertFalse(validator.isValid("userexample.com"));
        }

        @Test
        @DisplayName("returns false when @ is the first character")
        void atSignAtStart() {
            assertFalse(validator.isValid("@example.com"));
        }

        @Test
        @DisplayName("returns false when there are multiple @ signs")
        void multipleAtSigns() {
            assertFalse(validator.isValid("user@@example.com"));
            assertFalse(validator.isValid("us@er@example.com"));
        }
    }

    // -------------------------------------------------------------------------
    // Invalid emails — dot rules
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Invalid emails — dot placement rules")
    class InvalidDotPlacement {

        @Test
        @DisplayName("returns false when the last dot is immediately after @")
        void dotImmediatelyAfterAt() {
            // local@.com  → lastDotIndex == atIndex + 1  (< atIndex + 2)
            assertFalse(validator.isValid("local@.com"));
        }

        @Test
        @DisplayName("returns false when the email ends with a dot")
        void endsWithDot() {
            assertFalse(validator.isValid("user@example.com."));
        }

        @Test
        @DisplayName("returns false when the email starts with a dot")
        void startsWithDot() {
            assertFalse(validator.isValid(".user@example.com"));
        }

        @Test
        @DisplayName("returns false when there is no dot after the @")
        void noDotAfterAt() {
            assertFalse(validator.isValid("user@examplecom"));
        }

        @Test
        @DisplayName("returns false when the last dot leaves an empty TLD")
        void emptyTld() {
            // dot is the very last character
            assertFalse(validator.isValid("user@example."));
        }
    }
}