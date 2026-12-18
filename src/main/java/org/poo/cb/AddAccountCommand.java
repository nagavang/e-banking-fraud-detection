package org.poo.cb;

class AddAccountCommand implements Command {
    @Override
    public void execute(String[] args, BankContext context) throws Exceptions {
        context.users().getUser(args[2]).getPortofolio().addAccount(args[3]);
    }
}
