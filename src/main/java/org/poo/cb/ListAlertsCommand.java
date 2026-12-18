package org.poo.cb;

import org.poo.cb.fraud.AlertLog;
import java.util.Locale;

/** LIST ALERTS <email>: suspicious transfers made by the user, as JSON. */
class ListAlertsCommand implements Command {
    @Override
    public void execute(String[] args, BankContext context) throws Exceptions {
        String email = context.users().getUser(args[2]).getEmail();
        StringBuilder out = new StringBuilder("{\"email\":\"").append(email).append("\",\"alerts\":[");
        String separator = "";
        for (AlertLog.Alert alert : context.alertLog().alertsFor(email)) {
            out.append(separator)
               .append("{\"rule\":\"").append(alert.result().ruleName())
               .append("\",\"decision\":\"").append(alert.result().decision())
               .append("\",\"receiver\":\"").append(alert.transaction().getReceiverEmail())
               .append("\",\"amount\":\"").append(String.format(Locale.ROOT, "%.2f", alert.transaction().getAmount()))
               .append("\",\"currency\":\"").append(alert.transaction().getCurrency())
               .append("\",\"reason\":\"").append(alert.result().reason()).append("\"}");
            separator = ",";
        }
        System.out.println(out.append("]}"));
    }
}
