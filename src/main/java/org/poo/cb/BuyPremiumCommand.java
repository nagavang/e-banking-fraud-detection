package org.poo.cb;

class BuyPremiumCommand implements Command {
    static final double PREMIUM_PRICE_USD = 100;

    @Override
    public void execute(String[] args, BankContext context) throws Exceptions {
        Users.User user = context.users().getUser(args[2]);
        Account usd = user.getPortofolio().getAccount("USD");
        if (usd == null || usd.getMoney() < PREMIUM_PRICE_USD) {
            System.out.println("Insufficient amount in account for buying premium option");
            return;
        }
        usd.addMoney(-PREMIUM_PRICE_USD);
        user.upgradeToPremium();
    }
}
