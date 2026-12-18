package org.poo.cb.fraud;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Completed transfers, grouped by sender. In-memory, like the rest of the bank. */
public class TransactionHistory {
    private final Map<String, List<Transaction>> bySender = new HashMap<>();

    public void record(Transaction transaction) {
        bySender.computeIfAbsent(transaction.getSenderEmail(), k -> new ArrayList<>()).add(transaction);
    }

    /** Transfers made by {@code senderEmail} at or after {@code since}. */
    public long countSince(String senderEmail, Instant since) {
        return bySender.getOrDefault(senderEmail, List.of()).stream()
                .filter(t -> !t.getTimestamp().isBefore(since))
                .count();
    }
}
