package edu.university.wallet.model;

import edu.university.wallet.exception.InvalidWalletOperationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("UserAccount")
class ClaudeUserAccountTest {

    private static final String ID    = "acc-001";
    private static final String NAME  = "Alice Johnson";
    private static final String EMAIL = "alice@example.com";

    private UserAccount account;

    @BeforeEach
    void setUp() {
        account = new UserAccount(ID, NAME, EMAIL);
    }

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Constructor")
    class ConstructorTests {

        @Test
        @DisplayName("creates account with correct initial values")
        void initialState() {
            assertAll(
                    () -> assertEquals(ID,             account.getId()),
                    () -> assertEquals(NAME,           account.getFullName()),
                    () -> assertEquals(EMAIL,          account.getEmail()),
                    () -> assertEquals(BigDecimal.ZERO, account.getWalletBalance()),
                    () -> assertFalse(account.hasTransactions()),
                    () -> assertEquals(0,              account.getTransactionCount())
            );
        }

        @Test
        @DisplayName("trims whitespace from id, fullName, and email")
        void trimsWhitespace() {
            UserAccount acc = new UserAccount("  acc-002  ", "  Bob  ", "  bob@example.com  ");
            assertAll(
                    () -> assertEquals("acc-002",          acc.getId()),
                    () -> assertEquals("Bob",              acc.getFullName()),
                    () -> assertEquals("bob@example.com",  acc.getEmail())
            );
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        @DisplayName("throws when id is null, empty, or blank")
        void throwsForBlankId(String bad) {
            assertThrows(IllegalArgumentException.class,
                    () -> new UserAccount(bad, NAME, EMAIL));
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        @DisplayName("throws when fullName is null, empty, or blank")
        void throwsForBlankFullName(String bad) {
            assertThrows(IllegalArgumentException.class,
                    () -> new UserAccount(ID, bad, EMAIL));
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        @DisplayName("throws when email is null, empty, or blank")
        void throwsForBlankEmail(String bad) {
            assertThrows(IllegalArgumentException.class,
                    () -> new UserAccount(ID, NAME, bad));
        }
    }

    // -------------------------------------------------------------------------
    // credit()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("credit()")
    class CreditTests {

        @Test
        @DisplayName("increases balance by the credited amount")
        void increasesBalance() {
            account.credit(new BigDecimal("100.00"));
            assertEquals(new BigDecimal("100.00"), account.getWalletBalance());
        }

        @Test
        @DisplayName("accumulates multiple credits correctly")
        void accumulatesCredits() {
            account.credit(new BigDecimal("50.00"));
            account.credit(new BigDecimal("25.50"));
            assertEquals(new BigDecimal("75.50"), account.getWalletBalance());
        }

        @Test
        @DisplayName("throws for null amount")
        void throwsForNull() {
            assertThrows(InvalidWalletOperationException.class, () -> account.credit(null));
        }

        @Test
        @DisplayName("throws for zero amount")
        void throwsForZero() {
            assertThrows(InvalidWalletOperationException.class,
                    () -> account.credit(BigDecimal.ZERO));
        }

        @Test
        @DisplayName("throws for negative amount")
        void throwsForNegative() {
            assertThrows(InvalidWalletOperationException.class,
                    () -> account.credit(new BigDecimal("-1.00")));
        }
    }

    // -------------------------------------------------------------------------
    // debit()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("debit()")
    class DebitTests {

        @BeforeEach
        void addFunds() {
            account.credit(new BigDecimal("200.00"));
        }

        @Test
        @DisplayName("decreases balance by the debited amount")
        void decreasesBalance() {
            account.debit(new BigDecimal("80.00"));
            assertEquals(new BigDecimal("120.00"), account.getWalletBalance());
        }

        @Test
        @DisplayName("allows debiting exact balance (boundary)")
        void allowsDebitingExactBalance() {
            account.debit(new BigDecimal("200.00"));
            assertEquals(BigDecimal.ZERO, account.getWalletBalance());
        }

        @Test
        @DisplayName("throws when balance is insufficient")
        void throwsWhenInsufficientBalance() {
            assertThrows(InvalidWalletOperationException.class,
                    () -> account.debit(new BigDecimal("200.01")));
        }

        @Test
        @DisplayName("does not alter balance when debit fails")
        void balanceUnchangedAfterFail() {
            try {
                account.debit(new BigDecimal("999.00"));
            } catch (InvalidWalletOperationException ignored) {}
            assertEquals(new BigDecimal("200.00"), account.getWalletBalance());
        }

        @Test
        @DisplayName("throws for null amount")
        void throwsForNull() {
            assertThrows(InvalidWalletOperationException.class, () -> account.debit(null));
        }

        @Test
        @DisplayName("throws for zero amount")
        void throwsForZero() {
            assertThrows(InvalidWalletOperationException.class,
                    () -> account.debit(BigDecimal.ZERO));
        }

        @Test
        @DisplayName("throws for negative amount")
        void throwsForNegative() {
            assertThrows(InvalidWalletOperationException.class,
                    () -> account.debit(new BigDecimal("-10.00")));
        }

        @Test
        @DisplayName("throws on any debit when balance is zero")
        void throwsWhenBalanceIsZero() {
            // fresh account with zero balance
            UserAccount fresh = new UserAccount("x", "X", "x@x.com");
            assertThrows(InvalidWalletOperationException.class,
                    () -> fresh.debit(new BigDecimal("0.01")));
        }
    }

    // -------------------------------------------------------------------------
    // record() / getTransactionHistory()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("record() and getTransactionHistory()")
    class RecordTests {

        @Test
        @DisplayName("records a transaction and reflects it in history")
        void recordsTransaction() {
            account.record(makeTransaction(TransactionType.DEPOSIT));
            assertEquals(1, account.getTransactionCount());
            assertTrue(account.hasTransactions());
        }

        @Test
        @DisplayName("returns an unmodifiable view of the history")
        void historyIsUnmodifiable() {
            assertThrows(UnsupportedOperationException.class,
                    () -> account.getTransactionHistory().add(makeTransaction(TransactionType.DEPOSIT)));
        }

        @Test
        @DisplayName("throws when null transaction is recorded")
        void throwsForNull() {
            assertThrows(NullPointerException.class, () -> account.record(null));
        }
    }

    // -------------------------------------------------------------------------
    // getLatestTransaction()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("getLatestTransaction()")
    class LatestTransactionTests {

        @Test
        @DisplayName("returns empty Optional when no transactions exist")
        void emptyWhenNoTransactions() {
            assertEquals(Optional.empty(), account.getLatestTransaction());
        }

        @Test
        @DisplayName("returns the transaction with the latest timestamp")
        void returnsLatestByTimestamp() {
            Transaction older = makeTransactionAt(LocalDateTime.of(2025, 1, 1, 0, 0));
            Transaction newer = makeTransactionAt(LocalDateTime.of(2025, 6, 1, 0, 0));

            // record in reverse order to ensure it's picking by timestamp, not insertion
            account.record(newer);
            account.record(older);

            assertEquals(newer, account.getLatestTransaction().orElseThrow());
        }
    }

    // -------------------------------------------------------------------------
    // getTransactionsByType()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("getTransactionsByType()")
    class TransactionsByTypeTests {

        @Test
        @DisplayName("returns only transactions of the requested type")
        void filtersByType() {
            account.record(makeTransaction(TransactionType.DEPOSIT));
            account.record(makeTransaction(TransactionType.DEPOSIT));
            account.record(makeTransaction(TransactionType.WITHDRAWAL));

            assertEquals(2, account.getTransactionsByType(TransactionType.DEPOSIT).size());
            assertEquals(1, account.getTransactionsByType(TransactionType.WITHDRAWAL).size());
        }

        @Test
        @DisplayName("returns empty list when no transactions of that type exist")
        void emptyListWhenNoMatch() {
            account.record(makeTransaction(TransactionType.DEPOSIT));
            assertTrue(account.getTransactionsByType(TransactionType.WITHDRAWAL).isEmpty());
        }

        @Test
        @DisplayName("returns empty list for null type")
        void emptyListForNull() {
            account.record(makeTransaction(TransactionType.DEPOSIT));
            assertTrue(account.getTransactionsByType(null).isEmpty());
        }
    }

    // -------------------------------------------------------------------------
    // Totals
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Totals (getTotalDeposited, getTotalWithdrawn, etc.)")
    class TotalsTests {

        @Test
        @DisplayName("getTotalDeposited sums only DEPOSIT amounts")
        void totalDeposited() {
            account.record(makeTxWithAmount(TransactionType.DEPOSIT, "100.00"));
            account.record(makeTxWithAmount(TransactionType.DEPOSIT, "50.00"));
            account.record(makeTxWithAmount(TransactionType.WITHDRAWAL, "30.00"));

            assertEquals(new BigDecimal("150.00"), account.getTotalDeposited());
        }

        @Test
        @DisplayName("getTotalWithdrawn sums only WITHDRAWAL amounts")
        void totalWithdrawn() {
            account.record(makeTxWithAmount(TransactionType.WITHDRAWAL, "40.00"));
            account.record(makeTxWithAmount(TransactionType.DEPOSIT, "100.00"));

            assertEquals(new BigDecimal("40.00"), account.getTotalWithdrawn());
        }

        @Test
        @DisplayName("getTotalTransferredOut sums only TRANSFER_OUT amounts")
        void totalTransferredOut() {
            account.record(makeTxWithAmount(TransactionType.TRANSFER_OUT, "20.00"));
            account.record(makeTxWithAmount(TransactionType.TRANSFER_IN, "10.00"));

            assertEquals(new BigDecimal("20.00"), account.getTotalTransferredOut());
        }

        @Test
        @DisplayName("getTotalTransferredIn sums only TRANSFER_IN amounts")
        void totalTransferredIn() {
            account.record(makeTxWithAmount(TransactionType.TRANSFER_IN, "10.00"));
            account.record(makeTxWithAmount(TransactionType.TRANSFER_OUT, "20.00"));

            assertEquals(new BigDecimal("10.00"), account.getTotalTransferredIn());
        }

        @Test
        @DisplayName("returns ZERO when no matching transactions exist")
        void zeroWhenNoMatch() {
            assertEquals(BigDecimal.ZERO, account.getTotalDeposited());
            assertEquals(BigDecimal.ZERO, account.getTotalWithdrawn());
        }
    }

    // -------------------------------------------------------------------------
    // hasSameId()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("hasSameId()")
    class HasSameIdTests {

        @Test
        @DisplayName("returns true for matching id")
        void trueForSameId() {
            assertTrue(account.hasSameId(ID));
        }

        @Test
        @DisplayName("returns false for different id")
        void falseForDifferentId() {
            assertFalse(account.hasSameId("other-id"));
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private Transaction makeTransaction(TransactionType type) {
        return new Transaction("txn-" + System.nanoTime(), LocalDateTime.now(),
                new BigDecimal("10.00"), type, null, ID, BigDecimal.ZERO);
    }

    private Transaction makeTransactionAt(LocalDateTime timestamp) {
        return new Transaction("txn-" + System.nanoTime(), timestamp,
                new BigDecimal("10.00"), TransactionType.DEPOSIT, null, ID, BigDecimal.ZERO);
    }

    private Transaction makeTxWithAmount(TransactionType type, String amount) {
        return new Transaction("txn-" + System.nanoTime(), LocalDateTime.now(),
                new BigDecimal(amount), type, null, ID, BigDecimal.ZERO);
    }
}