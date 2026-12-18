package org.poo.cb.fraud;

import java.util.HashSet;
import java.util.Set;

/** Blocks transfers to or from accounts flagged by the security team. */
public class BlacklistRule extends FraudRule {
    private final Set<String> blacklisted = new HashSet<>();

    public BlacklistRule(Set<String> blacklistedEmails) {
        blacklisted.addAll(blacklistedEmails);
    }

    public void add(String email) {
        blacklisted.add(email);
    }

    @Override
    protected FraudCheckResult evaluate(Transaction t, TransactionHistory history) {
        if (blacklisted.contains(t.getSenderEmail())) {
            return flag(Decision.BLOCK, "sender " + t.getSenderEmail() + " is blacklisted");
        }
        if (blacklisted.contains(t.getReceiverEmail())) {
            return flag(Decision.BLOCK, "receiver " + t.getReceiverEmail() + " is blacklisted");
        }
        return FraudCheckResult.allow();
    }
}
