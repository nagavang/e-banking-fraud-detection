package org.poo.cb.fraud;

/** Result of a fraud check: what to do, which rule decided it and why. */
public record FraudCheckResult(Decision decision, String ruleName, String reason) {

    private static final FraudCheckResult ALLOWED = new FraudCheckResult(Decision.ALLOW, "none", "");

    public static FraudCheckResult allow() {
        return ALLOWED;
    }

    public boolean isSuspicious() {
        return decision != Decision.ALLOW;
    }
}
