package org.poo.cb.fraud;

import java.io.PrintStream;
import java.util.Locale;

/**
 * Observer that imitates an e-mail to the security team. Writes to an
 * injected stream (System.err by default) instead of a mail server, so the
 * normal program output is not mixed with alerts.
 */
public class EmailAlertNotifier implements FraudAlertListener {
    private final String recipient;
    private final PrintStream out;

    public EmailAlertNotifier(String recipient, PrintStream out) {
        this.recipient = recipient;
        this.out = out;
    }

    @Override
    public void onSuspiciousTransaction(Transaction t, FraudCheckResult r) {
        out.printf(Locale.ROOT, "[EMAIL to %s] %s %s: %s -> %s, %.2f %s (%s)%n",
                recipient, r.decision(), r.ruleName(), t.getSenderEmail(), t.getReceiverEmail(),
                t.getAmount(), t.getCurrency(), r.reason());
    }
}
