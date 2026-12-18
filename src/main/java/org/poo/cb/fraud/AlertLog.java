package org.poo.cb.fraud;

import java.util.ArrayList;
import java.util.List;

/** Observer that keeps alerts so they can be listed later (LIST ALERTS command). */
public class AlertLog implements FraudAlertListener {

    public record Alert(Transaction transaction, FraudCheckResult result) {
    }

    private final List<Alert> alerts = new ArrayList<>();

    @Override
    public void onSuspiciousTransaction(Transaction transaction, FraudCheckResult result) {
        alerts.add(new Alert(transaction, result));
    }

    public List<Alert> alertsFor(String email) {
        return alerts.stream()
                .filter(a -> a.transaction().getSenderEmail().equals(email))
                .toList();
    }

    public int size() {
        return alerts.size();
    }
}
