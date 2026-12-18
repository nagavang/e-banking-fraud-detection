package org.poo.cb;

class ExchangeMoneyCommand implements Command {
    @Override
    public void execute(String[] args, BankContext context) throws Exceptions {
        Portofolio portofolio = context.users().getUser(args[2]).getPortofolio();
        portofolio.exchangeMoney(Double.parseDouble(args[5]), args[3], args[4], context.exchangeRates());
    }
}
