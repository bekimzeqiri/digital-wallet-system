package edu.university.wallet.service;

import edu.university.wallet.exception.InvalidEmailException;
import edu.university.wallet.exception.UserNotFoundException;
import edu.university.wallet.model.UserAccount;
import edu.university.wallet.validation.EmailValidator;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class UserService {
    private final Map<String, UserAccount> usersById = new LinkedHashMap<>();
    private final EmailValidator emailValidator;

    public UserService() {
        this(new EmailValidator());
    }

    public UserService(EmailValidator emailValidator) {
        this.emailValidator = emailValidator;
    }

    public UserAccount createUser(String fullName, String email) {
        if (!emailValidator.isValid(email)) {
            throw new InvalidEmailException("Email is invalid: " + email);
        }
        if (emailExists(email)) {
            throw new InvalidEmailException("Email is already registered: " + email);
        }

        UserAccount account = new UserAccount(UUID.randomUUID().toString(), fullName, email.trim().toLowerCase());
        usersById.put(account.getId(), account);
        return account;
    }

    public UserAccount getUser(String userId) {
        return findUser(userId).orElseThrow(() -> new UserNotFoundException(userId));
    }

    public UserAccount getUserByEmail(String email) {
        return findUserByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));
    }

    public Optional<UserAccount> findUser(String userId) {
        if (userId == null || userId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(usersById.get(userId));
    }

    public Optional<UserAccount> findUserByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        String normalized = normalizeEmail(email);
        return usersById.values().stream()
                .filter(user -> user.getEmail().equals(normalized))
                .findFirst();
    }

    public Collection<UserAccount> getAllUsers() {
        return usersById.values();
    }

    public List<UserAccount> getUsersSortedByName() {
        return usersById.values().stream()
                .sorted(Comparator.comparing(UserAccount::getFullName, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toUnmodifiableList());
    }

    public int getUserCount() {
        return usersById.size();
    }

    public boolean emailExists(String email) {
        if (email == null) {
            return false;
        }
        String normalized = normalizeEmail(email);
        return usersById.values().stream()
                .anyMatch(user -> user.getEmail().equals(normalized));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
