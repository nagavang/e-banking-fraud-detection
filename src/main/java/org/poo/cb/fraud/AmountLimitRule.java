package org.poo.cb.fraud;

import java.util.Locale;

/** Blocks a single transfer above a limit, compared in USD so every currency gets the same limit. */
public class AmountLimitRule extends FraudRule {
    private final double limitUsd;
    private final CurrencyConverter converter;

    public AmountLimitRule(double limitUsd, CurrencyConverter converter) {
        this.limitUsd = limitUsd;
        this.converter = converter;
    }

    @Override
    protected FraudCheckResult evaluate(Transaction t, TransactionHistory history) {
        double usd = converter.toUsd(t.getCurrency(), t.getAmount());
        if (usd > limitUsd) {
            return flag(Decision.BLOCK, String.format(Locale.ROOT, "amount %.2f USD exceeds limit %.2f USD", usd, limitUsd));
        }
        return FraudCheckResult.allow();
    }
}
