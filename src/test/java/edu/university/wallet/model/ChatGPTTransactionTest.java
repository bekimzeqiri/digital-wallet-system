package edu.university.wallet.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatGPTTransactionTest {
    @Test
    void constructorRejectsMissingRequiredValues() {
        LocalDateTime now = LocalDateTime.now();

        assertAll(
                () -> assertThrows(NullPointerException.class,
                        () -> new Transaction(null, now, BigDecimal.ONE, TransactionType.DEPOSIT, null, "u1", BigDecimal.ONE)),
                () -> assertThrows(NullPointerException.class,
                        () -> new Transaction("t1", null, BigDecimal.ONE, TransactionType.DEPOSIT, null, "u1", BigDecimal.ONE)),
                () -> assertThrows(NullPointerException.class,
                        () -> new Transaction("t1", now, null, TransactionType.DEPOSIT, null, "u1", BigDecimal.ONE)),
                () -> assertThrows(NullPointerException.class,
                        () -> new Transaction("t1", now, BigDecimal.ONE, null, null, "u1", BigDecimal.ONE)),
                () -> assertThrows(NullPointerException.class,
                        () -> new Transaction("t1", now, BigDecimal.ONE, TransactionType.DEPOSIT, null, "u1", null))
        );
    }

    @Test
    void transferDetectionWorksForTransferTypesOnly() {
        Transaction transferOut = transaction(TransactionType.TRANSFER_OUT, "u1", "u2");
        Transaction transferIn = transaction(TransactionType.TRANSFER_IN, "u1", "u2");
        Transaction deposit = transaction(TransactionType.DEPOSIT, null, "u2");
        Transaction withdrawal = transaction(TransactionType.WITHDRAWAL, "u1", null);

        assertTrue(transferOut.isTransfer());
        assertTrue(transferIn.isTransfer());
        assertFalse(deposit.isTransfer());
        assertFalse(withdrawal.isTransfer());
    }

    @Test
    void involvesIncomingAndOutgoingHandleBlankAndNullUsers() {
        Transaction transfer = transaction(TransactionType.TRANSFER_OUT, "source-id", "target-id");

        assertTrue(transfer.involves("source-id"));
        assertTrue(transfer.involves("target-id"));
        assertFalse(transfer.involves("other-id"));
        assertFalse(transfer.involves(""));
        assertFalse(transfer.involves(null));
        assertTrue(transfer.isOutgoingFor("source-id"));
        assertFalse(transfer.isIncomingFor("target-id"));
    }

    @Test
    void depositsAreIncomingAndWithdrawalsAreOutgoing() {
        Transaction deposit = transaction(TransactionType.DEPOSIT, null, "user-id");
        Transaction withdrawal = transaction(TransactionType.WITHDRAWAL, "user-id", null);

        assertTrue(deposit.isIncomingFor("user-id"));
        assertFalse(deposit.isOutgoingFor("user-id"));
        assertTrue(withdrawal.isOutgoingFor("user-id"));
        assertFalse(withdrawal.isIncomingFor("user-id"));
    }

    private Transaction transaction(TransactionType type, String source, String target) {
        return new Transaction("t1", LocalDateTime.now(), new BigDecimal("10.00"), type,
                source, target, new BigDecimal("90.00"));
    }
}
