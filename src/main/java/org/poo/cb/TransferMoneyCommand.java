package org.poo.cb;

import org.poo.cb.fraud.Decision;
import org.poo.cb.fraud.FraudCheckResult;
import org.poo.cb.fraud.Transaction;

class TransferMoneyCommand implements Command {
    @Override
    public void execute(String[] args, BankContext context) throws Exceptions {
        Users.User user = context.users().getUser(args[2]);
        Users.User friend = context.users().getUser(args[3]);
        String currency = args[4];
        double amount = Double.parseDouble(args[5]);

        Portofolio portofolio = user.getPortofolio();
        Account from = portofolio.getAccount(currency);
        Account to = friend.getPortofolio().getAccount(currency);

        // 1. ordinary checks (funds, friendship), same messages as before
        portofolio.validateTransfer(amount, from, to, friend.getEmail());

        // 2. fraud check (Builder for the transaction, Chain of Responsibility inside)
        Transaction transaction = Transaction.builder()
                .sender(user.getEmail())
                .receiver(friend.getEmail())
                .currency(currency)
                .amount(amount)
                .senderBalance(from.getMoney())
                .timestamp(context.clock().instant())
                .build();
        FraudCheckResult check = context.fraudDetection().check(transaction);
        if (check.decision() == Decision.BLOCK) {
            System.out.println("Transfer blocked by fraud detection: " + check.reason());
            return;
        }

        // 3. move the money and remember the transfer for velocity checks
        portofolio.transferMoney(amount, from, to, friend.getEmail());
        context.fraudDetection().recordCompleted(transaction);
    }
}
