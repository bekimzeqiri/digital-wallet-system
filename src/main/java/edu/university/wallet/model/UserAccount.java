package edu.university.wallet.model;

import edu.university.wallet.exception.InvalidWalletOperationException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class UserAccount {
    private final String id;
    private final String fullName;
    private final String email;
    private BigDecimal walletBalance;
    private final List<Transaction> transactionHistory;

    public UserAccount(String id, String fullName, String email) {
        this.id = requireText(id, "id");
        this.fullName = requireText(fullName, "fullName");
        this.email = requireText(email, "email");
        this.walletBalance = BigDecimal.ZERO;
        this.transactionHistory = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public BigDecimal getWalletBalance() {
        return walletBalance;
    }

    public List<Transaction> getTransactionHistory() {
        return Collections.unmodifiableList(transactionHistory);
    }

    public void credit(BigDecimal amount) {
        requireMoney(amount);
        walletBalance = walletBalance.add(amount);
    }

    public void debit(BigDecimal amount) {
        requireMoney(amount);
        if (walletBalance.compareTo(amount) < 0) {
            throw new InvalidWalletOperationException("Insufficient balance");
        }
        walletBalance = walletBalance.subtract(amount);
    }

    public void record(Transaction transaction) {
        transactionHistory.add(Objects.requireNonNull(transaction, "transaction must not be null"));
    }

    public int getTransactionCount() {
        return transactionHistory.size();
    }

    public boolean hasTransactions() {
        return !transactionHistory.isEmpty();
    }

    public Optional<Transaction> getLatestTransaction() {
        return transactionHistory.stream()
                .max(Comparator.comparing(Transaction::getTimestamp));
    }

    public List<Transaction> getTransactionsByType(TransactionType type) {
        if (type == null) {
            return List.of();
        }
        return transactionHistory.stream()
                .filter(transaction -> transaction.getType() == type)
                .collect(Collectors.toUnmodifiableList());
    }

    public BigDecimal getTotalDeposited() {
        return totalFor(TransactionType.DEPOSIT);
    }

    public BigDecimal getTotalWithdrawn() {
        return totalFor(TransactionType.WITHDRAWAL);
    }

    public BigDecimal getTotalTransferredOut() {
        return totalFor(TransactionType.TRANSFER_OUT);
    }

    public BigDecimal getTotalTransferredIn() {
        return totalFor(TransactionType.TRANSFER_IN);
    }

    public boolean hasSameId(String otherId) {
        return id.equals(otherId);
    }

    private BigDecimal totalFor(TransactionType type) {
        return transactionHistory.stream()
                .filter(transaction -> transaction.getType() == type)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.trim();
    }

    private static void requireMoney(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidWalletOperationException("Amount must be positive");
        }
    }

    @Override
    public String toString() {
        return "UserAccount{" +
                "id='" + id + '\'' +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", walletBalance=" + walletBalance +
                '}';
    }
}
