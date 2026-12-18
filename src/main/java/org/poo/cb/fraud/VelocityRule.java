package org.poo.cb.fraud;

import java.time.Duration;
import java.util.Locale;

/** Many transfers in a short time is a typical sign of a stolen account. */
public class VelocityRule extends FraudRule {
    private final int maxTransfers;
    private final Duration window;

    public VelocityRule(int maxTransfers, Duration window) {
        this.maxTransfers = maxTransfers;
        this.window = window;
    }

    @Override
    protected FraudCheckResult evaluate(Transaction t, TransactionHistory history) {
        long recent = history.countSince(t.getSenderEmail(), t.getTimestamp().minus(window));
        if (recent >= maxTransfers) {
            return flag(Decision.REVIEW, String.format(Locale.ROOT, "%d transfers in the last %d s (limit %d)",
                    recent + 1, window.toSeconds(), maxTransfers));
        }
        return FraudCheckResult.allow();
    }
}
