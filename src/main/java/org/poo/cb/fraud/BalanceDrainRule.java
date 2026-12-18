package org.poo.cb.fraud;

import java.util.Locale;

/** Sending almost the whole balance at once is suspicious. */
public class BalanceDrainRule extends FraudRule {
    private final double maxShare;

    /** @param maxShare share of the balance, e.g. 0.9 = 90 % */
    public BalanceDrainRule(double maxShare) {
        this.maxShare = maxShare;
    }

    @Override
    protected FraudCheckResult evaluate(Transaction t, TransactionHistory history) {
        if (t.getSenderBalance() > 0 && t.getAmount() > t.getSenderBalance() * maxShare) {
            return flag(Decision.REVIEW, String.format(Locale.ROOT, "transfer is %.0f%% of the balance (limit %.0f%%)",
                    t.getAmount() / t.getSenderBalance() * 100, maxShare * 100));
        }
        return FraudCheckResult.allow();
    }
}
