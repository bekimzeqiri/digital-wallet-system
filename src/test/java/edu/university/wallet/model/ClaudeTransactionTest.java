package edu.university.wallet.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Transaction")
class ClaudeTransactionTest {

    private static final String ID = "txn-001";
    private static final LocalDateTime NOW = LocalDateTime.of(2025, 6, 1, 12, 0);
    private static final BigDecimal AMOUNT = new BigDecimal("50.00");
    private static final BigDecimal BALANCE = new BigDecimal("150.00");
    private static final String USER_A = "user-A";
    private static final String USER_B = "user-B";

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Constructor")
    class ConstructorTests {

        @Test
        @DisplayName("creates transaction with all valid fields")
        void createsWithAllValidFields() {
            Transaction tx = new Transaction(ID, NOW, AMOUNT, TransactionType.DEPOSIT,
                    null, USER_A, BALANCE);

            assertAll(
                    () -> assertEquals(ID, tx.getId()),
                    () -> assertEquals(NOW, tx.getTimestamp()),
                    () -> assertEquals(AMOUNT, tx.getAmount()),
                    () -> assertEquals(TransactionType.DEPOSIT, tx.getType()),
                    () -> assertNull(tx.getSourceUserId()),
                    () -> assertEquals(USER_A, tx.getTargetUserId()),
                    () -> assertEquals(BALANCE, tx.getBalanceAfter())
            );
        }

        @Test
        @DisplayName("allows null sourceUserId (e.g. for deposits)")
        void allowsNullSourceUserId() {
            assertDoesNotThrow(() ->
                    new Transaction(ID, NOW, AMOUNT, TransactionType.DEPOSIT, null, USER_A, BALANCE));
        }

        @Test
        @DisplayName("allows null targetUserId (e.g. for withdrawals)")
        void allowsNullTargetUserId() {
            assertDoesNotThrow(() ->
                    new Transaction(ID, NOW, AMOUNT, TransactionType.WITHDRAWAL, USER_A, null, BALANCE));
        }

        @Test
        @DisplayName("throws NullPointerException when id is null")
        void throwsWhenIdIsNull() {
            assertThrows(NullPointerException.class, () ->
                    new Transaction(null, NOW, AMOUNT, TransactionType.DEPOSIT, null, USER_A, BALANCE));
        }

        @Test
        @DisplayName("throws NullPointerException when timestamp is null")
        void throwsWhenTimestampIsNull() {
            assertThrows(NullPointerException.class, () ->
                    new Transaction(ID, null, AMOUNT, TransactionType.DEPOSIT, null, USER_A, BALANCE));
        }

        @Test
        @DisplayName("throws NullPointerException when amount is null")
        void throwsWhenAmountIsNull() {
            assertThrows(NullPointerException.class, () ->
                    new Transaction(ID, NOW, null, TransactionType.DEPOSIT, null, USER_A, BALANCE));
        }

        @Test
        @DisplayName("throws NullPointerException when type is null")
        void throwsWhenTypeIsNull() {
            assertThrows(NullPointerException.class, () ->
                    new Transaction(ID, NOW, AMOUNT, null, null, USER_A, BALANCE));
        }

        @Test
        @DisplayName("throws NullPointerException when balanceAfter is null")
        void throwsWhenBalanceAfterIsNull() {
            assertThrows(NullPointerException.class, () ->
                    new Transaction(ID, NOW, AMOUNT, TransactionType.DEPOSIT, null, USER_A, null));
        }
    }

    // -------------------------------------------------------------------------
    // isTransfer()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("isTransfer()")
    class IsTransferTests {

        @Test
        @DisplayName("returns true for TRANSFER_OUT")
        void trueForTransferOut() {
            Transaction tx = makeTransaction(TransactionType.TRANSFER_OUT, USER_A, USER_B);
            assertTrue(tx.isTransfer());
        }

        @Test
        @DisplayName("returns true for TRANSFER_IN")
        void trueForTransferIn() {
            Transaction tx = makeTransaction(TransactionType.TRANSFER_IN, USER_A, USER_B);
            assertTrue(tx.isTransfer());
        }

        @Test
        @DisplayName("returns false for DEPOSIT")
        void falseForDeposit() {
            Transaction tx = makeTransaction(TransactionType.DEPOSIT, null, USER_A);
            assertFalse(tx.isTransfer());
        }

        @Test
        @DisplayName("returns false for WITHDRAWAL")
        void falseForWithdrawal() {
            Transaction tx = makeTransaction(TransactionType.WITHDRAWAL, USER_A, null);
            assertFalse(tx.isTransfer());
        }
    }

    // -------------------------------------------------------------------------
    // involves()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("involves()")
    class InvolvesTests {

        private Transaction transferTx;

        @BeforeEach
        void setUp() {
            transferTx = makeTransaction(TransactionType.TRANSFER_OUT, USER_A, USER_B);
        }

        @Test
        @DisplayName("returns true when user is source")
        void trueWhenUserIsSource() {
            assertTrue(transferTx.involves(USER_A));
        }

        @Test
        @DisplayName("returns true when user is target")
        void trueWhenUserIsTarget() {
            assertTrue(transferTx.involves(USER_B));
        }

        @Test
        @DisplayName("returns false when user is not involved")
        void falseForUnrelatedUser() {
            assertFalse(transferTx.involves("user-C"));
        }

        @Test
        @DisplayName("returns false for null userId")
        void falseForNullUserId() {
            assertFalse(transferTx.involves(null));
        }

        @ParameterizedTest
        @ValueSource(strings = {"", "   "})
        @DisplayName("returns false for blank userId")
        void falseForBlankUserId(String blank) {
            assertFalse(transferTx.involves(blank));
        }
    }

    // -------------------------------------------------------------------------
    // isIncomingFor()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("isIncomingFor()")
    class IsIncomingForTests {

        @Test
        @DisplayName("true for DEPOSIT when user is targetUserId")
        void trueForDepositTarget() {
            Transaction tx = makeTransaction(TransactionType.DEPOSIT, null, USER_A);
            assertTrue(tx.isIncomingFor(USER_A));
        }

        @Test
        @DisplayName("true for TRANSFER_IN when user is targetUserId")
        void trueForTransferInTarget() {
            Transaction tx = makeTransaction(TransactionType.TRANSFER_IN, USER_A, USER_B);
            assertTrue(tx.isIncomingFor(USER_B));
        }

        @Test
        @DisplayName("false for WITHDRAWAL even if user is sourceUserId")
        void falseForWithdrawal() {
            Transaction tx = makeTransaction(TransactionType.WITHDRAWAL, USER_A, null);
            assertFalse(tx.isIncomingFor(USER_A));
        }

        @Test
        @DisplayName("false for TRANSFER_OUT")
        void falseForTransferOut() {
            Transaction tx = makeTransaction(TransactionType.TRANSFER_OUT, USER_A, USER_B);
            assertFalse(tx.isIncomingFor(USER_A));
        }

        @Test
        @DisplayName("false when user is not the targetUserId for a DEPOSIT")
        void falseWhenNotTarget() {
            Transaction tx = makeTransaction(TransactionType.DEPOSIT, null, USER_A);
            assertFalse(tx.isIncomingFor(USER_B));
        }

        @Test
        @DisplayName("false for null userId")
        void falseForNull() {
            Transaction tx = makeTransaction(TransactionType.DEPOSIT, null, USER_A);
            assertFalse(tx.isIncomingFor(null));
        }
    }

    // -------------------------------------------------------------------------
    // isOutgoingFor()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("isOutgoingFor()")
    class IsOutgoingForTests {

        @Test
        @DisplayName("true for WITHDRAWAL when user is sourceUserId")
        void trueForWithdrawalSource() {
            Transaction tx = makeTransaction(TransactionType.WITHDRAWAL, USER_A, null);
            assertTrue(tx.isOutgoingFor(USER_A));
        }

        @Test
        @DisplayName("true for TRANSFER_OUT when user is sourceUserId")
        void trueForTransferOutSource() {
            Transaction tx = makeTransaction(TransactionType.TRANSFER_OUT, USER_A, USER_B);
            assertTrue(tx.isOutgoingFor(USER_A));
        }

        @Test
        @DisplayName("false for DEPOSIT even if user is targetUserId")
        void falseForDeposit() {
            Transaction tx = makeTransaction(TransactionType.DEPOSIT, null, USER_A);
            assertFalse(tx.isOutgoingFor(USER_A));
        }

        @Test
        @DisplayName("false for TRANSFER_IN")
        void falseForTransferIn() {
            Transaction tx = makeTransaction(TransactionType.TRANSFER_IN, USER_A, USER_B);
            assertFalse(tx.isOutgoingFor(USER_B));
        }

        @Test
        @DisplayName("false when user is not sourceUserId")
        void falseWhenNotSource() {
            Transaction tx = makeTransaction(TransactionType.WITHDRAWAL, USER_A, null);
            assertFalse(tx.isOutgoingFor(USER_B));
        }

        @Test
        @DisplayName("false for null userId")
        void falseForNull() {
            Transaction tx = makeTransaction(TransactionType.WITHDRAWAL, USER_A, null);
            assertFalse(tx.isOutgoingFor(null));
        }
    }

    // -------------------------------------------------------------------------
    // toString()
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("toString() contains key fields")
    void toStringContainsKeyFields() {
        Transaction tx = makeTransaction(TransactionType.DEPOSIT, null, USER_A);
        String s = tx.toString();
        assertAll(
                () -> assertTrue(s.contains(ID)),
                () -> assertTrue(s.contains("DEPOSIT")),
                () -> assertTrue(s.contains(USER_A))
        );
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private Transaction makeTransaction(TransactionType type, String source, String target) {
        return new Transaction(ID, NOW, AMOUNT, type, source, target, BALANCE);
    }
}