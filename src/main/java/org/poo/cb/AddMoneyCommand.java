package org.poo.cb;

class AddMoneyCommand implements Command {
    @Override
    public void execute(String[] args, BankContext context) throws Exceptions {
        context.users().getUser(args[2]).getPortofolio().addMoney(Double.parseDouble(args[4]), args[3]);
    }
}
