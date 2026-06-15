package edu.university.wallet.model;

import edu.university.wallet.exception.InvalidWalletOperationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class GeminiUserAccountTest {
    private UserAccount account;

    @BeforeEach
    void setUp() {
        account = new UserAccount("user-123", "Alice Johnson", "alice@example.com");
    }

    @Test
    void shouldCreditBalanceCorrectly() {
        account.credit(new BigDecimal("100.50"));
        assertEquals(new BigDecimal("100.50"), account.getWalletBalance());
    }

    @Test
    void shouldDebitBalanceWhenFundsAreSufficient() {
        account.credit(new BigDecimal("100.00"));
        account.debit(new BigDecimal("40.00"));
        assertEquals(new BigDecimal("60.00"), account.getWalletBalance());
    }

    @Test
    void shouldThrowExceptionWhenDebitingInsufficientFunds() {
        account.credit(new BigDecimal("50.00"));

        Exception exception = assertThrows(InvalidWalletOperationException.class, () -> {
            account.debit(new BigDecimal("100.00"));
        });

        assertEquals("Insufficient balance", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionForNullOrNegativeAmounts() {
        assertThrows(InvalidWalletOperationException.class, () -> account.credit(null));
        assertThrows(InvalidWalletOperationException.class, () -> account.credit(new BigDecimal("-10.00")));
        assertThrows(InvalidWalletOperationException.class, () -> account.credit(BigDecimal.ZERO));
    }
}
