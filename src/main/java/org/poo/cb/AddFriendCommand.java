package org.poo.cb;

class AddFriendCommand implements Command {
    @Override
    public void execute(String[] args, BankContext context) throws Exceptions {
        context.users().addFriend(args[2], args[3]);
        context.users().addFriend(args[3], args[2]);
    }
}
