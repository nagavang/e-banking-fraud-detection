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
