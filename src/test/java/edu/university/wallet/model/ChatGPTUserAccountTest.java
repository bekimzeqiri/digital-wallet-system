package edu.university.wallet.model;

import edu.university.wallet.exception.InvalidWalletOperationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatGPTUserAccountTest {
    @Test
    void constructorTrimsRequiredFieldsAndStartsEmpty() {
        UserAccount account = new UserAccount("  id-1  ", "  Full Name  ", "  email@example.com  ");

        assertEquals("id-1", account.getId());
        assertEquals("Full Name", account.getFullName());
        assertEquals("email@example.com", account.getEmail());
        assertEquals(BigDecimal.ZERO, account.getWalletBalance());
        assertFalse(account.hasTransactions());
    }

    @Test
    void constructorRejectsBlankRequiredFields() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new UserAccount(null, "Name", "email@example.com")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new UserAccount("id", " ", "email@example.com")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new UserAccount("id", "Name", ""))
        );
    }

    @Test
    void creditAndDebitChangeBalance() {
        UserAccount account = new UserAccount("id-1", "Full Name", "email@example.com");

        account.credit(new BigDecimal("55.50"));
        account.debit(new BigDecimal("5.25"));

        assertEquals(new BigDecimal("50.25"), account.getWalletBalance());
    }

    @Test
    void creditAndDebitRejectInvalidAmounts() {
        UserAccount account = new UserAccount("id-1", "Full Name", "email@example.com");

        assertAll(
                () -> assertThrows(InvalidWalletOperationException.class, () -> account.credit(null)),
                () -> assertThrows(InvalidWalletOperationException.class, () -> account.credit(BigDecimal.ZERO)),
                () -> assertThrows(InvalidWalletOperationException.class, () -> account.credit(new BigDecimal("-1"))),
                () -> assertThrows(InvalidWalletOperationException.class, () -> account.debit(null)),
                () -> assertThrows(InvalidWalletOperationException.class, () -> account.debit(BigDecimal.ZERO)),
                () -> assertThrows(InvalidWalletOperationException.class, () -> account.debit(new BigDecimal("-1")))
        );
    }

    @Test
    void debitRejectsAmountGreaterThanBalance() {
        UserAccount account = new UserAccount("id-1", "Full Name", "email@example.com");
        account.credit(new BigDecimal("20.00"));

        assertThrows(InvalidWalletOperationException.class, () -> account.debit(new BigDecimal("20.01")));
        assertEquals(new BigDecimal("20.00"), account.getWalletBalance());
    }

    @Test
    void transactionHistoryIsUnmodifiableAndCanBeSummarized() {
        UserAccount account = new UserAccount("id-1", "Full Name", "email@example.com");
        Transaction deposit = transaction("t1", TransactionType.DEPOSIT, null, "id-1", "30.00");
        Transaction withdrawal = transaction("t2", TransactionType.WITHDRAWAL, "id-1", null, "12.00");
        Transaction transferIn = transaction("t3", TransactionType.TRANSFER_IN, "id-2", "id-1", "8.00");
        Transaction transferOut = transaction("t4", TransactionType.TRANSFER_OUT, "id-1", "id-2", "3.00");

        account.record(deposit);
        account.record(withdrawal);
        account.record(transferIn);
        account.record(transferOut);

        assertEquals(4, account.getTransactionCount());
        assertEquals(new BigDecimal("30.00"), account.getTotalDeposited());
        assertEquals(new BigDecimal("12.00"), account.getTotalWithdrawn());
        assertEquals(new BigDecimal("8.00"), account.getTotalTransferredIn());
        assertEquals(new BigDecimal("3.00"), account.getTotalTransferredOut());
        assertEquals(List.of(withdrawal), account.getTransactionsByType(TransactionType.WITHDRAWAL));
        assertTrue(account.getLatestTransaction().isPresent());
        assertThrows(UnsupportedOperationException.class,
                () -> account.getTransactionHistory().add(deposit));
    }

    @Test
    void nullTransactionTypeReturnsEmptyList() {
        UserAccount account = new UserAccount("id-1", "Full Name", "email@example.com");

        assertTrue(account.getTransactionsByType(null).isEmpty());
    }

    private Transaction transaction(String id, TransactionType type, String source, String target, String amount) {
        return new Transaction(id, LocalDateTime.now(), new BigDecimal(amount), type,
                source, target, new BigDecimal("100.00"));
    }
}
