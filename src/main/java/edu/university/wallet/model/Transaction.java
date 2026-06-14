package edu.university.wallet.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class Transaction {
    private final String id;
    private final LocalDateTime timestamp;
    private final BigDecimal amount;
    private final TransactionType type;
    private final String sourceUserId;
    private final String targetUserId;
    private final BigDecimal balanceAfter;

    public Transaction(String id, LocalDateTime timestamp, BigDecimal amount, TransactionType type,
                       String sourceUserId, String targetUserId, BigDecimal balanceAfter) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp must not be null");
        this.amount = Objects.requireNonNull(amount, "amount must not be null");
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.sourceUserId = sourceUserId;
        this.targetUserId = targetUserId;
        this.balanceAfter = Objects.requireNonNull(balanceAfter, "balanceAfter must not be null");
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransactionType getType() {
        return type;
    }

    public String getSourceUserId() {
        return sourceUserId;
    }

    public String getTargetUserId() {
        return targetUserId;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public boolean isTransfer() {
        return type == TransactionType.TRANSFER_IN || type == TransactionType.TRANSFER_OUT;
    }

    public boolean involves(String userId) {
        if (userId == null || userId.isBlank()) {
            return false;
        }
        return userId.equals(sourceUserId) || userId.equals(targetUserId);
    }

    public boolean isIncomingFor(String userId) {
        return userId != null && userId.equals(targetUserId)
                && (type == TransactionType.DEPOSIT || type == TransactionType.TRANSFER_IN);
    }

    public boolean isOutgoingFor(String userId) {
        return userId != null && userId.equals(sourceUserId)
                && (type == TransactionType.WITHDRAWAL || type == TransactionType.TRANSFER_OUT);
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id='" + id + '\'' +
                ", timestamp=" + timestamp +
                ", amount=" + amount +
                ", type=" + type +
                ", sourceUserId='" + sourceUserId + '\'' +
                ", targetUserId='" + targetUserId + '\'' +
                ", balanceAfter=" + balanceAfter +
                '}';
    }
}
