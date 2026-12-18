package org.poo.cb;

class CreateUserCommand implements Command {
    @Override
    public void execute(String[] args, BankContext context) throws Exceptions {
        StringBuilder address = new StringBuilder();
        for (int i = 5; i < args.length; i++) {
            address.append(args[i]).append(' ');
        }
        context.users().addUser(new Users.User(args[2], args[3], args[4], address.toString().trim()));
    }
}

class AddFriendCommand implements Command {
    @Override
    public void execute(String[] args, BankContext context) throws Exceptions {
        context.users().addFriend(args[2], args[3]);
        context.users().addFriend(args[3], args[2]);
    }
}

class ListUserCommand implements Command {
    @Override
    public void execute(String[] args, BankContext context) throws Exceptions {
        System.out.print(context.users().listUser(args[2]));
    }
}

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
