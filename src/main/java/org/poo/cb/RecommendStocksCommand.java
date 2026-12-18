package org.poo.cb;

class RecommendStocksCommand implements Command {
    @Override
    public void execute(String[] args, BankContext context) {
        new RecommendStock(context.stocks().getStocks()).performAction(context.stocks().getStocks());
    }
}
