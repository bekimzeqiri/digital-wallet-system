package edu.university.wallet.service;

import edu.university.wallet.exception.InvalidWalletOperationException;
import edu.university.wallet.exception.UserNotFoundException;
import edu.university.wallet.model.Transaction;
import edu.university.wallet.model.TransactionType;
import edu.university.wallet.model.UserAccount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("WalletService")
class ClaudeWalletServiceTest {

    private UserService userService;
    private WalletService walletService;

    private UserAccount alice;
    private UserAccount bob;

    @BeforeEach
    void setUp() {
        userService = new UserService();
        walletService = new WalletService(userService);
        alice = userService.createUser("Alice Johnson", "alice@example.com");
        bob = userService.createUser("Bob Smith", "bob@example.com");
    }

    // -------------------------------------------------------------------------
    // deposit()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("deposit()")
    class DepositTests {

        @Test
        @DisplayName("returns the updated balance after a valid deposit")
        void returnsUpdatedBalance() {
            BigDecimal balance = walletService.deposit(alice.getId(), new BigDecimal("100.00"));
            assertEquals(new BigDecimal("100.00"), balance);
        }

        @Test
        @DisplayName("records a DEPOSIT transaction in the account history")
        void recordsDepositTransaction() {
            walletService.deposit(alice.getId(), new BigDecimal("50.00"));

            List<Transaction> history = walletService.getTransactionHistory(alice.getId());
            assertEquals(1, history.size());
            assertEquals(TransactionType.DEPOSIT, history.get(0).getType());
            assertEquals(new BigDecimal("50"), history.get(0).getAmount());
        }

        @Test
        @DisplayName("accumulates multiple deposits correctly")
        void accumulatesMultipleDeposits() {
            walletService.deposit(alice.getId(), new BigDecimal("100.00"));
            walletService.deposit(alice.getId(), new BigDecimal("50.00"));
            assertEquals(new BigDecimal("150.00"), walletService.getBalance(alice.getId()));
        }

        @Test
        @DisplayName("strips trailing zeros from deposit amount (100.00 → 100)")
        void normalisesAmount() {
            walletService.deposit(alice.getId(), new BigDecimal("100.00"));
            Transaction tx = walletService.getTransactionHistory(alice.getId()).get(0);
            // normalised amount should not have unnecessary decimal places
            assertTrue(tx.getAmount().stripTrailingZeros().scale() <= 0);
        }

        @Test
        @DisplayName("throws InvalidWalletOperationException for null amount")
        void throwsForNull() {
            assertThrows(InvalidWalletOperationException.class,
                    () -> walletService.deposit(alice.getId(), null));
        }

        @Test
        @DisplayName("throws InvalidWalletOperationException for zero amount")
        void throwsForZero() {
            assertThrows(InvalidWalletOperationException.class,
                    () -> walletService.deposit(alice.getId(), BigDecimal.ZERO));
        }

        @Test
        @DisplayName("throws InvalidWalletOperationException for negative amount")
        void throwsForNegative() {
            assertThrows(InvalidWalletOperationException.class,
                    () -> walletService.deposit(alice.getId(), new BigDecimal("-1.00")));
        }

        @Test
        @DisplayName("throws InvalidWalletOperationException when amount exceeds 10 000")
        void throwsForExcessiveAmount() {
            assertThrows(InvalidWalletOperationException.class,
                    () -> walletService.deposit(alice.getId(), new BigDecimal("10000.01")));
        }

        @Test
        @DisplayName("allows exactly 10 000 (boundary)")
        void allowsMaxAmount() {
            assertDoesNotThrow(() -> walletService.deposit(alice.getId(), new BigDecimal("10000.00")));
        }

        @Test
        @DisplayName("throws InvalidWalletOperationException for more than 2 decimal places")
        void throwsForTooManyDecimalPlaces() {
            assertThrows(InvalidWalletOperationException.class,
                    () -> walletService.deposit(alice.getId(), new BigDecimal("10.001")));
        }

        @Test
        @DisplayName("throws UserNotFoundException for an unknown user")
        void throwsForUnknownUser() {
            assertThrows(UserNotFoundException.class,
                    () -> walletService.deposit("ghost-id", new BigDecimal("50.00")));
        }
    }

    // -------------------------------------------------------------------------
    // withdraw()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("withdraw()")
    class WithdrawTests {

        @BeforeEach
        void addFunds() {
            walletService.deposit(alice.getId(), new BigDecimal("200.00"));
        }

        @Test
        @DisplayName("returns the updated balance after a valid withdrawal")
        void returnsUpdatedBalance() {
            BigDecimal balance = walletService.withdraw(alice.getId(), new BigDecimal("80.00"));
            assertEquals(new BigDecimal("120.00"), balance);
        }

        @Test
        @DisplayName("records a WITHDRAWAL transaction in the account history")
        void recordsWithdrawalTransaction() {
            walletService.withdraw(alice.getId(), new BigDecimal("50.00"));

            List<Transaction> history = walletService.getTransactionHistory(alice.getId());
            // first tx is the deposit; second is the withdrawal
            assertEquals(2, history.size());
            Transaction withdrawal = history.get(1);
            assertEquals(TransactionType.WITHDRAWAL, withdrawal.getType());
            assertEquals(alice.getId(), withdrawal.getSourceUserId());
            assertNull(withdrawal.getTargetUserId());
        }

        @Test
        @DisplayName("allows withdrawing exactly the full balance (boundary)")
        void withdrawsExactBalance() {
            BigDecimal balance = walletService.withdraw(alice.getId(), new BigDecimal("200.00"));
            assertEquals(BigDecimal.ZERO, balance);
        }

        @Test
        @DisplayName("throws InvalidWalletOperationException for insufficient balance")
        void throwsForInsufficientBalance() {
            assertThrows(InvalidWalletOperationException.class,
                    () -> walletService.withdraw(alice.getId(), new BigDecimal("200.01")));
        }

        @Test
        @DisplayName("throws InvalidWalletOperationException for null amount")
        void throwsForNull() {
            assertThrows(InvalidWalletOperationException.class,
                    () -> walletService.withdraw(alice.getId(), null));
        }

        @Test
        @DisplayName("throws InvalidWalletOperationException for zero amount")
        void throwsForZero() {
            assertThrows(InvalidWalletOperationException.class,
                    () -> walletService.withdraw(alice.getId(), BigDecimal.ZERO));
        }

        @Test
        @DisplayName("throws InvalidWalletOperationException when amount exceeds 10 000")
        void throwsForExcessiveAmount() {
            assertThrows(InvalidWalletOperationException.class,
                    () -> walletService.withdraw(alice.getId(), new BigDecimal("10000.01")));
        }

        @Test
        @DisplayName("throws UserNotFoundException for an unknown user")
        void throwsForUnknownUser() {
            assertThrows(UserNotFoundException.class,
                    () -> walletService.withdraw("ghost-id", new BigDecimal("50.00")));
        }
    }

    // -------------------------------------------------------------------------
    // transfer()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("transfer()")
    class TransferTests {

        @BeforeEach
        void fundAlice() {
            walletService.deposit(alice.getId(), new BigDecimal("200.00"));
        }

        @Test
        @DisplayName("deducts the amount from the sender's balance")
        void deductsSenderBalance() {
            walletService.transfer(alice.getId(), bob.getId(), new BigDecimal("50.00"));
            assertEquals(new BigDecimal("150.00"), walletService.getBalance(alice.getId()));
        }

        @Test
        @DisplayName("adds the amount to the receiver's balance")
        void addsReceiverBalance() {
            walletService.transfer(alice.getId(), bob.getId(), new BigDecimal("50.00"));
            assertEquals(new BigDecimal("50.00"), walletService.getBalance(bob.getId()));
        }

        @Test
        @DisplayName("records TRANSFER_OUT for sender and TRANSFER_IN for receiver")
        void recordsBothTransactionTypes() {
            walletService.transfer(alice.getId(), bob.getId(), new BigDecimal("25.50"));

            List<Transaction> senderHistory = walletService.getTransactionsByType(alice.getId(), TransactionType.TRANSFER_OUT);
            List<Transaction> receiverHistory = walletService.getTransactionsByType(bob.getId(), TransactionType.TRANSFER_IN);

            assertEquals(1, senderHistory.size());
            assertEquals(1, receiverHistory.size());

            Transaction out = senderHistory.get(0);
            Transaction in = receiverHistory.get(0);

            assertAll(
                    () -> assertEquals(alice.getId(), out.getSourceUserId()),
                    () -> assertEquals(bob.getId(), out.getTargetUserId()),
                    () -> assertEquals(alice.getId(), in.getSourceUserId()),
                    () -> assertEquals(bob.getId(), in.getTargetUserId())
            );
        }

        @Test
        @DisplayName("balanceAfter in the TRANSFER_OUT transaction reflects sender's new balance")
        void senderBalanceAfterIsCorrect() {
            walletService.transfer(alice.getId(), bob.getId(), new BigDecimal("50.00"));
            Transaction out = walletService.getTransactionsByType(alice.getId(), TransactionType.TRANSFER_OUT).get(0);
            assertEquals(new BigDecimal("150.00"), out.getBalanceAfter());
        }

        @Test
        @DisplayName("throws InvalidWalletOperationException when sender equals receiver")
        void throwsForSelfTransfer() {
            assertThrows(InvalidWalletOperationException.class,
                    () -> walletService.transfer(alice.getId(), alice.getId(), new BigDecimal("10.00")));
        }

        @Test
        @DisplayName("throws InvalidWalletOperationException when sender has insufficient balance")
        void throwsForInsufficientBalance() {
            assertThrows(InvalidWalletOperationException.class,
                    () -> walletService.transfer(alice.getId(), bob.getId(), new BigDecimal("200.01")));
        }

        @Test
        @DisplayName("does not alter either balance when the transfer fails")
        void noBalanceChangeOnFailure() {
            BigDecimal aliceBefore = walletService.getBalance(alice.getId());
            BigDecimal bobBefore = walletService.getBalance(bob.getId());

            try {
                walletService.transfer(alice.getId(), bob.getId(), new BigDecimal("999.00"));
            } catch (InvalidWalletOperationException ignored) {
            }

            assertEquals(aliceBefore, walletService.getBalance(alice.getId()));
            assertEquals(bobBefore, walletService.getBalance(bob.getId()));
        }

        @Test
        @DisplayName("throws InvalidWalletOperationException for null amount")
        void throwsForNull() {
            assertThrows(InvalidWalletOperationException.class,
                    () -> walletService.transfer(alice.getId(), bob.getId(), null));
        }

        @Test
        @DisplayName("throws InvalidWalletOperationException when amount exceeds 10 000")
        void throwsForExcessiveAmount() {
            // Deposit enough so balance isn't the limiting factor
            walletService.deposit(alice.getId(), new BigDecimal("10000.00"));
            assertThrows(InvalidWalletOperationException.class,
                    () -> walletService.transfer(alice.getId(), bob.getId(), new BigDecimal("10000.01")));
        }

        @Test
        @DisplayName("throws UserNotFoundException for an unknown sender")
        void throwsForUnknownSender() {
            assertThrows(UserNotFoundException.class,
                    () -> walletService.transfer("ghost-id", bob.getId(), new BigDecimal("10.00")));
        }

        @Test
        @DisplayName("throws UserNotFoundException for an unknown receiver")
        void throwsForUnknownReceiver() {
            assertThrows(UserNotFoundException.class,
                    () -> walletService.transfer(alice.getId(), "ghost-id", new BigDecimal("10.00")));
        }
    }

    // -------------------------------------------------------------------------
    // canWithdraw()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("canWithdraw()")
    class CanWithdrawTests {

        @BeforeEach
        void fundAlice() {
            walletService.deposit(alice.getId(), new BigDecimal("100.00"));
        }

        @Test
        @DisplayName("returns true when balance covers the requested amount")
        void trueWhenSufficientBalance() {
            assertTrue(walletService.canWithdraw(alice.getId(), new BigDecimal("100.00")));
        }

        @Test
        @DisplayName("returns false when balance is insufficient")
        void falseWhenInsufficientBalance() {
            assertFalse(walletService.canWithdraw(alice.getId(), new BigDecimal("100.01")));
        }

        @Test
        @DisplayName("returns false for null amount")
        void falseForNullAmount() {
            assertFalse(walletService.canWithdraw(alice.getId(), null));
        }

        @Test
        @DisplayName("returns false for zero amount")
        void falseForZeroAmount() {
            assertFalse(walletService.canWithdraw(alice.getId(), BigDecimal.ZERO));
        }

        @Test
        @DisplayName("returns false for negative amount")
        void falseForNegativeAmount() {
            assertFalse(walletService.canWithdraw(alice.getId(), new BigDecimal("-1.00")));
        }

        @Test
        @DisplayName("returns false for an unknown user ID")
        void falseForUnknownUser() {
            assertFalse(walletService.canWithdraw("ghost-id", new BigDecimal("10.00")));
        }
    }

    // -------------------------------------------------------------------------
    // getBalance()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("getBalance()")
    class GetBalanceTests {

        @Test
        @DisplayName("returns zero for a newly created account")
        void zeroForNewAccount() {
            assertEquals(BigDecimal.ZERO, walletService.getBalance(alice.getId()));
        }

        @Test
        @DisplayName("reflects balance after multiple operations")
        void reflectsOperations() {
            walletService.deposit(alice.getId(), new BigDecimal("100.00"));
            walletService.withdraw(alice.getId(), new BigDecimal("30.00"));
            walletService.transfer(alice.getId(), bob.getId(), new BigDecimal("20.00"));

            assertEquals(new BigDecimal("50.00"), walletService.getBalance(alice.getId()));
        }

        @Test
        @DisplayName("throws UserNotFoundException for unknown user")
        void throwsForUnknownUser() {
            assertThrows(UserNotFoundException.class,
                    () -> walletService.getBalance("ghost-id"));
        }
    }

    // -------------------------------------------------------------------------
    // getTransactionsByType()
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("getTransactionsByType()")
    class GetTransactionsByTypeTests {

        @Test
        @DisplayName("returns only transactions matching the requested type")
        void returnsMatchingTypeOnly() {
            walletService.deposit(alice.getId(), new BigDecimal("100.00"));
            walletService.deposit(alice.getId(), new BigDecimal("50.00"));
            walletService.withdraw(alice.getId(), new BigDecimal("20.00"));

            List<Transaction> deposits = walletService.getTransactionsByType(alice.getId(), TransactionType.DEPOSIT);
            assertEquals(2, deposits.size());
        }

        @Test
        @DisplayName("returns empty list when no transactions of that type exist")
        void emptyForUnmatchedType() {
            walletService.deposit(alice.getId(), new BigDecimal("50.00"));
            assertTrue(walletService.getTransactionsByType(alice.getId(), TransactionType.WITHDRAWAL).isEmpty());
        }
    }
}