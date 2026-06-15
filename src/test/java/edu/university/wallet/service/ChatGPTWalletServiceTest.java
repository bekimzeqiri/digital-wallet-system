package edu.university.wallet.service;

import edu.university.wallet.exception.InvalidWalletOperationException;
import edu.university.wallet.model.Transaction;
import edu.university.wallet.model.TransactionType;
import edu.university.wallet.model.UserAccount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChatGPTWalletServiceTest {
    private UserService userService;
    private WalletService walletService;
    private UserAccount sender;
    private UserAccount receiver;

    @BeforeEach
    void setUp() {
        userService = new UserService();
        walletService = new WalletService(userService);
        sender = userService.createUser("Alice Walker", "alice@example.com");
        receiver = userService.createUser("Bob Stone", "bob@example.com");
    }

    @Test
    void depositIncreasesBalanceAndRecordsTransaction() {
        BigDecimal balance = walletService.deposit(sender.getId(), new BigDecimal("150.00"));

        assertEquals(new BigDecimal("150"), balance);
        assertEquals(new BigDecimal("150"), sender.getWalletBalance());
        assertEquals(1, sender.getTransactionCount());

        Transaction transaction = sender.getTransactionHistory().get(0);
        assertEquals(TransactionType.DEPOSIT, transaction.getType());
        assertEquals(sender.getId(), transaction.getTargetUserId());
        assertNull(transaction.getSourceUserId());
        assertEquals(new BigDecimal("150"), transaction.getBalanceAfter());
        assertTrue(transaction.isIncomingFor(sender.getId()));
    }

    @Test
    void depositRejectsZeroNegativeNullTooPreciseAndTooLargeAmounts() {
        assertAll(
                () -> assertThrows(InvalidWalletOperationException.class,
                        () -> walletService.deposit(sender.getId(), BigDecimal.ZERO)),
                () -> assertThrows(InvalidWalletOperationException.class,
                        () -> walletService.deposit(sender.getId(), new BigDecimal("-0.01"))),
                () -> assertThrows(InvalidWalletOperationException.class,
                        () -> walletService.deposit(sender.getId(), null)),
                () -> assertThrows(InvalidWalletOperationException.class,
                        () -> walletService.deposit(sender.getId(), new BigDecimal("10.001"))),
                () -> assertThrows(InvalidWalletOperationException.class,
                        () -> walletService.deposit(sender.getId(), new BigDecimal("10000.01")))
        );
        assertEquals(BigDecimal.ZERO, sender.getWalletBalance());
        assertFalse(sender.hasTransactions());
    }

    @Test
    void withdrawDecreasesBalanceAndRecordsTransaction() {
        walletService.deposit(sender.getId(), new BigDecimal("90.00"));

        BigDecimal balance = walletService.withdraw(sender.getId(), new BigDecimal("40.00"));

        assertEquals(new BigDecimal("50"), balance);
        assertEquals(2, sender.getTransactionCount());

        Transaction withdrawal = sender.getLatestTransaction().orElseThrow();
        assertEquals(TransactionType.WITHDRAWAL, withdrawal.getType());
        assertEquals(sender.getId(), withdrawal.getSourceUserId());
        assertNull(withdrawal.getTargetUserId());
        assertEquals(new BigDecimal("50"), withdrawal.getBalanceAfter());
        assertTrue(withdrawal.isOutgoingFor(sender.getId()));
    }

    @Test
    void withdrawRejectsInvalidAmountsAndInsufficientBalance() {
        walletService.deposit(sender.getId(), new BigDecimal("25.00"));

        assertAll(
                () -> assertThrows(InvalidWalletOperationException.class,
                        () -> walletService.withdraw(sender.getId(), BigDecimal.ZERO)),
                () -> assertThrows(InvalidWalletOperationException.class,
                        () -> walletService.withdraw(sender.getId(), new BigDecimal("-3.00"))),
                () -> assertThrows(InvalidWalletOperationException.class,
                        () -> walletService.withdraw(sender.getId(), null)),
                () -> assertThrows(InvalidWalletOperationException.class,
                        () -> walletService.withdraw(sender.getId(), new BigDecimal("5.999"))),
                () -> assertThrows(InvalidWalletOperationException.class,
                        () -> walletService.withdraw(sender.getId(), new BigDecimal("25.01")))
        );
        assertEquals(new BigDecimal("25"), sender.getWalletBalance());
    }

    @Test
    void transferMovesMoneyBetweenUsersAndRecordsBothSides() {
        walletService.deposit(sender.getId(), new BigDecimal("200.00"));

        walletService.transfer(sender.getId(), receiver.getId(), new BigDecimal("75.50"));

        assertEquals(new BigDecimal("124.5"), walletService.getBalance(sender.getId()));
        assertEquals(new BigDecimal("75.5"), walletService.getBalance(receiver.getId()));

        Transaction outgoing = sender.getLatestTransaction().orElseThrow();
        Transaction incoming = receiver.getLatestTransaction().orElseThrow();

        assertEquals(TransactionType.TRANSFER_OUT, outgoing.getType());
        assertEquals(TransactionType.TRANSFER_IN, incoming.getType());
        assertEquals(sender.getId(), outgoing.getSourceUserId());
        assertEquals(receiver.getId(), outgoing.getTargetUserId());
        assertEquals(sender.getId(), incoming.getSourceUserId());
        assertEquals(receiver.getId(), incoming.getTargetUserId());
        assertTrue(outgoing.isTransfer());
        assertTrue(incoming.isTransfer());
        assertEquals(new BigDecimal("124.5"), outgoing.getBalanceAfter());
        assertEquals(new BigDecimal("75.5"), incoming.getBalanceAfter());
    }

    @Test
    void transferRejectsSameAccountAndDoesNotChangeBalance() {
        walletService.deposit(sender.getId(), new BigDecimal("80.00"));

        assertThrows(InvalidWalletOperationException.class,
                () -> walletService.transfer(sender.getId(), sender.getId(), new BigDecimal("10.00")));

        assertEquals(new BigDecimal("80"), sender.getWalletBalance());
        assertEquals(1, sender.getTransactionCount());
    }

    @Test
    void transferRejectsInvalidAmountAndInsufficientBalance() {
        walletService.deposit(sender.getId(), new BigDecimal("30.00"));

        assertAll(
                () -> assertThrows(InvalidWalletOperationException.class,
                        () -> walletService.transfer(sender.getId(), receiver.getId(), BigDecimal.ZERO)),
                () -> assertThrows(InvalidWalletOperationException.class,
                        () -> walletService.transfer(sender.getId(), receiver.getId(), new BigDecimal("-1.00"))),
                () -> assertThrows(InvalidWalletOperationException.class,
                        () -> walletService.transfer(sender.getId(), receiver.getId(), null)),
                () -> assertThrows(InvalidWalletOperationException.class,
                        () -> walletService.transfer(sender.getId(), receiver.getId(), new BigDecimal("1.111"))),
                () -> assertThrows(InvalidWalletOperationException.class,
                        () -> walletService.transfer(sender.getId(), receiver.getId(), new BigDecimal("30.01")))
        );
        assertEquals(new BigDecimal("30"), sender.getWalletBalance());
        assertEquals(BigDecimal.ZERO, receiver.getWalletBalance());
    }

    @Test
    void canWithdrawHandlesMissingUsersAndInvalidAmounts() {
        walletService.deposit(sender.getId(), new BigDecimal("12.00"));

        assertTrue(walletService.canWithdraw(sender.getId(), new BigDecimal("12.00")));
        assertFalse(walletService.canWithdraw(sender.getId(), new BigDecimal("12.01")));
        assertFalse(walletService.canWithdraw(sender.getId(), BigDecimal.ZERO));
        assertFalse(walletService.canWithdraw("missing", BigDecimal.ONE));
        assertFalse(walletService.canWithdraw(null, BigDecimal.ONE));
    }

    @Test
    void getTransactionsByTypeFiltersHistory() {
        walletService.deposit(sender.getId(), new BigDecimal("100.00"));
        walletService.withdraw(sender.getId(), new BigDecimal("10.00"));
        walletService.transfer(sender.getId(), receiver.getId(), new BigDecimal("25.00"));

        List<Transaction> withdrawals = walletService.getTransactionsByType(sender.getId(), TransactionType.WITHDRAWAL);
        List<Transaction> transfers = walletService.getTransactionsByType(sender.getId(), TransactionType.TRANSFER_OUT);

        assertEquals(1, withdrawals.size());
        assertEquals(new BigDecimal("10"), withdrawals.get(0).getAmount());
        assertEquals(1, transfers.size());
        assertEquals(new BigDecimal("25"), transfers.get(0).getAmount());
    }
}
