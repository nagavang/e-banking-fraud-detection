package org.poo.cb.fraud;

/** Observer: notified about every suspicious (REVIEW or BLOCK) transfer. */
@FunctionalInterface
public interface FraudAlertListener {
    void onSuspiciousTransaction(Transaction transaction, FraudCheckResult result);
}
