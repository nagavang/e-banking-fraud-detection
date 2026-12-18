package org.poo.cb.fraud;

/**
 * Chain of Responsibility: each rule either decides (returns a suspicious
 * result) or passes the transaction to the next rule.
 *
 * Why a chain and not one big method with if/else: rules are added,
 * removed and reordered by configuration, each rule is tested alone, and a
 * new rule does not touch existing code (Open/Closed, Single Responsibility).
 *
 * Order matters: the first rule that fires wins, so BLOCK rules are placed
 * before REVIEW rules.
 */
public abstract class FraudRule {
    private FraudRule next;

    /** Links the next rule and returns it, so a chain reads a.linkWith(b).linkWith(c). */
    public FraudRule linkWith(FraudRule next) {
        this.next = next;
        return next;
    }

    public final FraudCheckResult check(Transaction transaction, TransactionHistory history) {
        FraudCheckResult result = evaluate(transaction, history);
        if (result.isSuspicious()) {
            return result;
        }
        return next == null ? FraudCheckResult.allow() : next.check(transaction, history);
    }

    /** Rule-specific logic; return {@link FraudCheckResult#allow()} to pass the transaction on. */
    protected abstract FraudCheckResult evaluate(Transaction transaction, TransactionHistory history);

    protected FraudCheckResult flag(Decision decision, String reason) {
        return new FraudCheckResult(decision, getClass().getSimpleName(), reason);
    }
}
