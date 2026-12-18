package org.poo.cb.fraud;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Entry point of the fraud module.
 *  - runs a transaction through the rule chain (Chain of Responsibility);
 *  - is the Subject of the Observer pattern: listeners subscribe and are
 *    notified about suspicious transfers without the service knowing what
 *    they do (log, e-mail, SMS, dashboard...).
 */
public class FraudDetectionService {
    public static final double DEFAULT_LIMIT_USD = 50_000;
    public static final int DEFAULT_MAX_TRANSFERS = 5;
    public static final Duration DEFAULT_WINDOW = Duration.ofMinutes(1);
    public static final double DEFAULT_MAX_BALANCE_SHARE = 0.9;

    private final FraudRule chain;
    private final TransactionHistory history;
    private final List<FraudAlertListener> listeners = new CopyOnWriteArrayList<>();

    public FraudDetectionService(FraudRule chain, TransactionHistory history) {
        this.chain = chain;
        this.history = history;
    }

    /** Default configuration: BLOCK rules first, then REVIEW rules. */
    public static FraudDetectionService withDefaultRules(CurrencyConverter converter) {
        FraudRule chain = new BlacklistRule(Set.of());
        chain.linkWith(new AmountLimitRule(DEFAULT_LIMIT_USD, converter))
             .linkWith(new VelocityRule(DEFAULT_MAX_TRANSFERS, DEFAULT_WINDOW))
             .linkWith(new BalanceDrainRule(DEFAULT_MAX_BALANCE_SHARE));
        return new FraudDetectionService(chain, new TransactionHistory());
    }

    public void subscribe(FraudAlertListener listener) {
        listeners.add(listener);
    }

    public void unsubscribe(FraudAlertListener listener) {
        listeners.remove(listener);
    }

    public FraudCheckResult check(Transaction transaction) {
        FraudCheckResult result = chain.check(transaction, history);
        if (result.isSuspicious()) {
            for (FraudAlertListener listener : listeners) {
                listener.onSuspiciousTransaction(transaction, result);
            }
        }
        return result;
    }

    /** Called after the money actually moved; only completed transfers count for velocity. */
    public void recordCompleted(Transaction transaction) {
        history.record(transaction);
    }
}
