package edu.university.wallet.service;

import edu.university.wallet.exception.InvalidEmailException;
import edu.university.wallet.exception.UserNotFoundException;
import edu.university.wallet.model.UserAccount;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChatGPTUserServiceTest {
    @Test
    void createUserStoresNormalizedEmailAndZeroBalance() {
        UserService userService = new UserService();

        UserAccount user = userService.createUser("  Jane Doe  ", "  JANE@Example.COM  ");

        assertNotNull(user.getId());
        assertEquals("Jane Doe", user.getFullName());
        assertEquals("jane@example.com", user.getEmail());
        assertEquals(0, user.getWalletBalance().signum());
        assertEquals(1, userService.getUserCount());
        assertSame(user, userService.getUser(user.getId()));
    }

    @Test
    void createUserRejectsInvalidAndDuplicateEmails() {
        UserService userService = new UserService();
        userService.createUser("First User", "first@example.com");

        assertAll(
                () -> assertThrows(InvalidEmailException.class,
                        () -> userService.createUser("Bad User", "missing-at-symbol")),
                () -> assertThrows(InvalidEmailException.class,
                        () -> userService.createUser("Bad User", "a@b")),
                () -> assertThrows(InvalidEmailException.class,
                        () -> userService.createUser("Bad User", "bad @example.com")),
                () -> assertThrows(InvalidEmailException.class,
                        () -> userService.createUser("Duplicate User", "FIRST@example.com"))
        );
        assertEquals(1, userService.getUserCount());
    }

    @Test
    void getUserThrowsWhenIdIsUnknownBlankOrNull() {
        UserService userService = new UserService();

        assertAll(
                () -> assertThrows(UserNotFoundException.class, () -> userService.getUser("missing-id")),
                () -> assertThrows(UserNotFoundException.class, () -> userService.getUser(" ")),
                () -> assertThrows(UserNotFoundException.class, () -> userService.getUser(null))
        );
    }

    @Test
    void findUserByEmailIsCaseInsensitiveAndTrimsInput() {
        UserService userService = new UserService();
        UserAccount user = userService.createUser("Case Test", "case@example.com");

        assertTrue(userService.findUserByEmail(" CASE@example.COM ").isPresent());
        assertSame(user, userService.getUserByEmail("case@example.com"));
        assertFalse(userService.findUserByEmail("other@example.com").isPresent());
        assertFalse(userService.findUserByEmail(null).isPresent());
    }

    @Test
    void usersCanBeReturnedSortedByName() {
        UserService userService = new UserService();
        userService.createUser("Charlie Delta", "charlie@example.com");
        userService.createUser("alice Beta", "alice@example.com");
        userService.createUser("Bob Alpha", "bob@example.com");

        List<UserAccount> sorted = userService.getUsersSortedByName();

        assertEquals(List.of("alice Beta", "Bob Alpha", "Charlie Delta"),
                sorted.stream().map(UserAccount::getFullName).toList());
        assertThrows(UnsupportedOperationException.class, () -> sorted.add(sorted.get(0)));
    }
}
