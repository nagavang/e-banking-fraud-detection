package org.poo.cb;

class AddAccountCommand implements Command {
    @Override
    public void execute(String[] args, BankContext context) throws Exceptions {
        context.users().getUser(args[2]).getPortofolio().addAccount(args[3]);
    }
}

class AddMoneyCommand implements Command {
    @Override
    public void execute(String[] args, BankContext context) throws Exceptions {
        context.users().getUser(args[2]).getPortofolio().addMoney(Double.parseDouble(args[4]), args[3]);
    }
}

class ExchangeMoneyCommand implements Command {
    @Override
    public void execute(String[] args, BankContext context) throws Exceptions {
        Portofolio portofolio = context.users().getUser(args[2]).getPortofolio();
        portofolio.exchangeMoney(Double.parseDouble(args[5]), args[3], args[4], context.exchangeRates());
    }
}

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
        portofolio.transferMoney(amount, from, to, friend.getEmail());
    }
}

class ListPortfolioCommand implements Command {
    @Override
    public void execute(String[] args, BankContext context) throws Exceptions {
        System.out.print(context.users().getUser(args[2]).getPortofolio().listPortfolio());
    }
}
