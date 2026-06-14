package edu.university.wallet.service;

import edu.university.wallet.exception.InvalidWalletOperationException;
import edu.university.wallet.model.Transaction;
import edu.university.wallet.model.TransactionType;
import edu.university.wallet.model.UserAccount;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class WalletService {
    private static final BigDecimal MAX_TRANSACTION_AMOUNT = new BigDecimal("10000.00");

    private final UserService userService;

    public WalletService(UserService userService) {
        this.userService = userService;
    }

    public BigDecimal deposit(String userId, BigDecimal amount) {
        requirePositive(amount, "Deposit amount must be positive");
        UserAccount account = userService.getUser(userId);

        BigDecimal normalizedAmount = normalizeAmount(amount);
        account.credit(normalizedAmount);
        account.record(newTransaction(normalizedAmount, TransactionType.DEPOSIT, null,
                account.getId(), account.getWalletBalance()));
        return account.getWalletBalance();
    }

    public BigDecimal withdraw(String userId, BigDecimal amount) {
        requirePositive(amount, "Withdrawal amount must be positive");
        UserAccount account = userService.getUser(userId);

        BigDecimal normalizedAmount = normalizeAmount(amount);
        account.debit(normalizedAmount);
        account.record(newTransaction(normalizedAmount, TransactionType.WITHDRAWAL, account.getId(),
                null, account.getWalletBalance()));
        return account.getWalletBalance();
    }

    public void transfer(String senderId, String receiverId, BigDecimal amount) {
        requirePositive(amount, "Transfer amount must be positive");
        BigDecimal normalizedAmount = normalizeAmount(amount);

        UserAccount sender = userService.getUser(senderId);
        UserAccount receiver = userService.getUser(receiverId);
        if (sender.hasSameId(receiver.getId())) {
            throw new InvalidWalletOperationException("Cannot transfer money to the same account");
        }

        sender.debit(normalizedAmount);
        receiver.credit(normalizedAmount);

        Transaction transferOut = newTransaction(normalizedAmount, TransactionType.TRANSFER_OUT,
                sender.getId(), receiver.getId(), sender.getWalletBalance());
        Transaction transferIn = newTransaction(normalizedAmount, TransactionType.TRANSFER_IN,
                sender.getId(), receiver.getId(), receiver.getWalletBalance());
        sender.record(transferOut);
        receiver.record(transferIn);
    }

    public BigDecimal getBalance(String userId) {
        return userService.getUser(userId).getWalletBalance();
    }

    public List<Transaction> getTransactionHistory(String userId) {
        return userService.getUser(userId).getTransactionHistory();
    }

    public List<Transaction> getTransactionsByType(String userId, TransactionType type) {
        return userService.getUser(userId).getTransactionsByType(type);
    }

    public boolean canWithdraw(String userId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        return userService.findUser(userId)
                .map(account -> account.getWalletBalance().compareTo(amount) >= 0)
                .orElse(false);
    }

    private Transaction newTransaction(BigDecimal amount, TransactionType type, String sourceUserId,
                                       String targetUserId, BigDecimal balanceAfter) {
        return new Transaction(UUID.randomUUID().toString(), LocalDateTime.now(), amount, type,
                sourceUserId, targetUserId, balanceAfter);
    }

    private void requirePositive(BigDecimal amount, String message) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidWalletOperationException(message);
        }
        if (amount.scale() > 2) {
            throw new InvalidWalletOperationException("Amount cannot have more than two decimal places");
        }
        if (amount.compareTo(MAX_TRANSACTION_AMOUNT) > 0) {
            throw new InvalidWalletOperationException("Amount exceeds the single transaction limit");
        }
    }

    private BigDecimal normalizeAmount(BigDecimal amount) {
        return amount.stripTrailingZeros().scale() < 0 ? amount.setScale(0) : amount.stripTrailingZeros();
    }
}
