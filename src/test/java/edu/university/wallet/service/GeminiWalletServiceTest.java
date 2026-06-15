package edu.university.wallet.service;

import edu.university.wallet.exception.InvalidWalletOperationException;
import edu.university.wallet.model.UserAccount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeminiWalletServiceTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private WalletService walletService;

    private UserAccount sender;
    private UserAccount receiver;

    @BeforeEach
    void setUp() {
        sender = new UserAccount("sender-id", "Alice", "alice@example.com");
        receiver = new UserAccount("receiver-id", "Bob", "bob@example.com");
    }

    @Test
    void shouldDepositSuccessfullyAndRecordTransaction() {
        // Arrange
        when(userService.getUser("sender-id")).thenReturn(sender);
        BigDecimal depositAmount = new BigDecimal("100.00");

        // Act
        BigDecimal newBalance = walletService.deposit("sender-id", depositAmount);

        // Assert
        assertEquals(0, newBalance.compareTo(new BigDecimal("100.00")));
        assertEquals(1, sender.getTransactionCount());
        verify(userService, times(1)).getUser("sender-id"); // Verify dependency was called
    }

    @Test
    void shouldThrowExceptionWhenDepositExceedsLimit() {
        // Act & Assert
        Exception exception = assertThrows(InvalidWalletOperationException.class, () -> {
            walletService.deposit("sender-id", new BigDecimal("10001.00"));
        });
        assertEquals("Amount exceeds the single transaction limit", exception.getMessage());
    }

    @Test
    void shouldTransferMoneyBetweenAccountsSuccessfully() {
        // Arrange
        sender.credit(new BigDecimal("200.00")); // Setup initial balance
        when(userService.getUser("sender-id")).thenReturn(sender);
        when(userService.getUser("receiver-id")).thenReturn(receiver);

        // Act
        walletService.transfer("sender-id", "receiver-id", new BigDecimal("50.00"));

        // Assert
        assertEquals(0, sender.getWalletBalance().compareTo(new BigDecimal("150.00")));
        assertEquals(0, receiver.getWalletBalance().compareTo(new BigDecimal("50.00")));

        // Both should have a transaction recorded
        assertEquals(1, sender.getTransactionCount());
        assertEquals(1, receiver.getTransactionCount());
    }

    @Test
    void shouldThrowExceptionWhenTransferringToSelf() {
        // Arrange
        when(userService.getUser("sender-id")).thenReturn(sender);

        // Act & Assert
        Exception exception = assertThrows(InvalidWalletOperationException.class, () -> {
            walletService.transfer("sender-id", "sender-id", new BigDecimal("50.00"));
        });
        assertEquals("Cannot transfer money to the same account", exception.getMessage());
    }
}
