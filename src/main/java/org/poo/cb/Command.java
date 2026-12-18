package org.poo.cb;

/**
 * Command pattern: every console command is one object with one method.
 *
 * Original design: three "command groups" (UserCommand, AccountCommand,
 * StockCommand), each with a switch over an enum, plus string lists in
 * ExecuteCommand. Adding a command meant editing three places. Now a new
 * command is one new class plus one line in {@link CommandRegistry}.
 */
interface Command {
    void execute(String[] args, BankContext context) throws Exceptions;
}
