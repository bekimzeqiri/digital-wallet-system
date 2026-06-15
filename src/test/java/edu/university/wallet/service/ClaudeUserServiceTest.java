package edu.university.wallet.service;

import edu.university.wallet.exception.InvalidEmailException;
import edu.university.wallet.exception.UserNotFoundException;
import edu.university.wallet.model.UserAccount;
import edu.university.wallet.validation.EmailValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("UserService")
class ClaudeUserServiceTest {

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService();
    }

    // -------------------------------------------------------------------------
    // createUser()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("createUser()")
    class CreateUserTests {

        @Test
        @DisplayName("returns a UserAccount with the given name and normalised email")
        void returnsAccountWithCorrectFields() {
            UserAccount account = userService.createUser("Alice Johnson", "Alice@Example.COM");

            assertAll(
                    () -> assertNotNull(account.getId()),
                    () -> assertEquals("Alice Johnson", account.getFullName()),
                    () -> assertEquals("alice@example.com", account.getEmail())  // normalised
            );
        }

        @Test
        @DisplayName("assigns unique IDs to distinct users")
        void assignsUniqueIds() {
            UserAccount a = userService.createUser("Alice", "alice@example.com");
            UserAccount b = userService.createUser("Bob", "bob@example.com");
            assertNotEquals(a.getId(), b.getId());
        }

        @Test
        @DisplayName("increments user count after each creation")
        void incrementsUserCount() {
            assertEquals(0, userService.getUserCount());
            userService.createUser("Alice", "alice@example.com");
            assertEquals(1, userService.getUserCount());
            userService.createUser("Bob", "bob@example.com");
            assertEquals(2, userService.getUserCount());
        }

        @Test
        @DisplayName("throws InvalidEmailException for an invalid email format")
        void throwsForInvalidEmail() {
            assertThrows(InvalidEmailException.class,
                    () -> userService.createUser("Alice", "not-an-email"));
        }

        @Test
        @DisplayName("throws InvalidEmailException when email is already registered (case-insensitive)")
        void throwsForDuplicateEmail() {
            userService.createUser("Alice", "alice@example.com");

            assertThrows(InvalidEmailException.class,
                    () -> userService.createUser("Alice2", "ALICE@EXAMPLE.COM"));
        }

        @Test
        @DisplayName("treats emails with surrounding whitespace as equivalent to their trimmed form")
        void rejectsDuplicateEmailWithWhitespace() {
            userService.createUser("Alice", "alice@example.com");

            assertThrows(InvalidEmailException.class,
                    () -> userService.createUser("Alice2", "  alice@example.com  "));
        }
    }

    // -------------------------------------------------------------------------
    // getUser()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("getUser()")
    class GetUserTests {

        @Test
        @DisplayName("returns the correct account for a known user ID")
        void returnsKnownUser() {
            UserAccount created = userService.createUser("Alice", "alice@example.com");
            UserAccount found = userService.getUser(created.getId());
            assertEquals(created.getId(), found.getId());
        }

        @Test
        @DisplayName("throws UserNotFoundException for an unknown user ID")
        void throwsForUnknownId() {
            assertThrows(UserNotFoundException.class,
                    () -> userService.getUser("does-not-exist"));
        }

        @Test
        @DisplayName("throws UserNotFoundException for a null user ID")
        void throwsForNull() {
            assertThrows(UserNotFoundException.class,
                    () -> userService.getUser(null));
        }
    }

    // -------------------------------------------------------------------------
    // getUserByEmail()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("getUserByEmail()")
    class GetUserByEmailTests {

        @Test
        @DisplayName("finds a user by their normalised email address")
        void findsByNormalisedEmail() {
            UserAccount created = userService.createUser("Alice", "alice@example.com");
            UserAccount found = userService.getUserByEmail("ALICE@EXAMPLE.COM");
            assertEquals(created.getId(), found.getId());
        }

        @Test
        @DisplayName("throws UserNotFoundException for an unknown email")
        void throwsForUnknownEmail() {
            assertThrows(UserNotFoundException.class,
                    () -> userService.getUserByEmail("nobody@example.com"));
        }
    }

    // -------------------------------------------------------------------------
    // findUser()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("findUser()")
    class FindUserTests {

        @Test
        @DisplayName("returns non-empty Optional for an existing user")
        void returnsPresent() {
            UserAccount created = userService.createUser("Alice", "alice@example.com");
            Optional<UserAccount> result = userService.findUser(created.getId());
            assertTrue(result.isPresent());
        }

        @Test
        @DisplayName("returns empty Optional for a non-existent ID")
        void returnsEmpty() {
            assertTrue(userService.findUser("ghost").isEmpty());
        }

        @ParameterizedTest
        @ValueSource(strings = {"", "   "})
        @DisplayName("returns empty Optional for blank ID")
        void returnsEmptyForBlank(String blank) {
            assertTrue(userService.findUser(blank).isEmpty());
        }

        @Test
        @DisplayName("returns empty Optional for null ID")
        void returnsEmptyForNull() {
            assertTrue(userService.findUser(null).isEmpty());
        }
    }

    // -------------------------------------------------------------------------
    // findUserByEmail()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("findUserByEmail()")
    class FindUserByEmailTests {

        @Test
        @DisplayName("returns present Optional for an existing email (case-insensitive)")
        void returnsPresent() {
            userService.createUser("Alice", "alice@example.com");
            assertTrue(userService.findUserByEmail("ALICE@EXAMPLE.COM").isPresent());
        }

        @Test
        @DisplayName("returns empty Optional for unknown email")
        void returnsEmpty() {
            assertTrue(userService.findUserByEmail("ghost@example.com").isEmpty());
        }

        @Test
        @DisplayName("returns empty Optional for null email")
        void returnsEmptyForNull() {
            assertTrue(userService.findUserByEmail(null).isEmpty());
        }
    }

    // -------------------------------------------------------------------------
    // getUsersSortedByName()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("getUsersSortedByName()")
    class GetUsersSortedByNameTests {

        @Test
        @DisplayName("returns users sorted alphabetically, case-insensitive")
        void sortedAlphabetically() {
            userService.createUser("Zara", "zara@example.com");
            userService.createUser("alice", "alice@example.com");
            userService.createUser("Bob", "bob@example.com");

            List<UserAccount> sorted = userService.getUsersSortedByName();

            assertEquals("alice", sorted.get(0).getFullName());
            assertEquals("Bob", sorted.get(1).getFullName());
            assertEquals("Zara", sorted.get(2).getFullName());
        }

        @Test
        @DisplayName("returns empty list when no users exist")
        void emptyWhenNoUsers() {
            assertTrue(userService.getUsersSortedByName().isEmpty());
        }
    }

    // -------------------------------------------------------------------------
    // emailExists()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("emailExists()")
    class EmailExistsTests {

        @Test
        @DisplayName("returns true for a registered email (case-insensitive)")
        void trueForRegistered() {
            userService.createUser("Alice", "alice@example.com");
            assertTrue(userService.emailExists("ALICE@EXAMPLE.COM"));
        }

        @Test
        @DisplayName("returns false for an unregistered email")
        void falseForUnregistered() {
            assertFalse(userService.emailExists("nobody@example.com"));
        }

        @Test
        @DisplayName("returns false for null")
        void falseForNull() {
            assertFalse(userService.emailExists(null));
        }
    }

    // -------------------------------------------------------------------------
    // Custom EmailValidator injection
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Custom EmailValidator injection")
    class CustomValidatorTests {

        @Test
        @DisplayName("uses the injected EmailValidator for validation")
        void usesInjectedValidator() {
            // Anonymous subclass that rejects every email
            EmailValidator rejectAll = new EmailValidator() {
                @Override
                public boolean isValid(String email) {
                    return false;
                }
            };
            UserService svc = new UserService(rejectAll);
            assertThrows(InvalidEmailException.class,
                    () -> svc.createUser("Alice", "alice@example.com"));
        }

        @Test
        @DisplayName("accepts any email when validator always returns true")
        void acceptsWithPermissiveValidator() {
            // Anonymous subclass that accepts every email
            //code change needed here cuz it didnt compile
            EmailValidator acceptAll = new EmailValidator() {
                @Override
                public boolean isValid(String email) {
                    return true;
                }
            };
            UserService svc = new UserService(acceptAll);
            assertDoesNotThrow(() -> svc.createUser("Alice", "not-technically-valid"));
        }
    }
}