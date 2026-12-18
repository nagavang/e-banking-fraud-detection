package org.poo.cb.fraud;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable money transfer checked by the fraud module.
 *
 * Builder pattern: the transaction has six fields, several of the same type
 * (two e-mails, two doubles). A constructor call like
 * new Transaction(a, b, "EUR", 500, 1500, now) is easy to get wrong; the
 * builder names each value and validates the object before it exists.
 */
public final class Transaction {
    private final String senderEmail;
    private final String receiverEmail;
    private final String currency;
    private final double amount;
    private final double senderBalance;
    private final Instant timestamp;

    private Transaction(Builder builder) {
        this.senderEmail = builder.senderEmail;
        this.receiverEmail = builder.receiverEmail;
        this.currency = builder.currency;
        this.amount = builder.amount;
        this.senderBalance = builder.senderBalance;
        this.timestamp = builder.timestamp;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public String getReceiverEmail() {
        return receiverEmail;
    }

    public String getCurrency() {
        return currency;
    }

    public double getAmount() {
        return amount;
    }

    /** Balance of the sender's account before the transfer. */
    public double getSenderBalance() {
        return senderBalance;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public static final class Builder {
        private String senderEmail;
        private String receiverEmail;
        private String currency;
        private double amount;
        private double senderBalance;
        private Instant timestamp;

        private Builder() {
        }

        public Builder sender(String email) {
            this.senderEmail = email;
            return this;
        }

        public Builder receiver(String email) {
            this.receiverEmail = email;
            return this;
        }

        public Builder currency(String currency) {
            this.currency = currency;
            return this;
        }

        public Builder amount(double amount) {
            this.amount = amount;
            return this;
        }

        public Builder senderBalance(double balance) {
            this.senderBalance = balance;
            return this;
        }

        public Builder timestamp(Instant timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Transaction build() {
            Objects.requireNonNull(senderEmail, "sender is required");
            Objects.requireNonNull(receiverEmail, "receiver is required");
            Objects.requireNonNull(currency, "currency is required");
            if (amount <= 0) {
                throw new IllegalArgumentException("amount must be positive");
            }
            if (timestamp == null) {
                timestamp = Instant.now();
            }
            return new Transaction(this);
        }
    }
}
