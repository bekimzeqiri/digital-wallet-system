package edu.university.wallet.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String userId) {
        super("User account was not found: " + userId);
    }
}
