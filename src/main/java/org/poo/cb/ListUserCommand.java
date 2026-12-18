package org.poo.cb;

class ListUserCommand implements Command {
    @Override
    public void execute(String[] args, BankContext context) throws Exceptions {
        System.out.print(context.users().listUser(args[2]));
    }
}
