package org.poo.cb;

class ListPortfolioCommand implements Command {
    @Override
    public void execute(String[] args, BankContext context) throws Exceptions {
        System.out.print(context.users().getUser(args[2]).getPortofolio().listPortfolio());
    }
}
