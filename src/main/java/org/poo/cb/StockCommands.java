package org.poo.cb;

class BuyStocksCommand implements Command {
    @Override
    public void execute(String[] args, BankContext context) throws Exceptions {
        Users.User user = context.users().getUser(args[2]);
        String stockName = args[3];
        double quantity = Double.parseDouble(args[4]);

        RecommendStock recommendations = new RecommendStock(context.stocks().getStocks());
        BuyStock buyStock = new BuyStock(stockName);
        buyStock.performAction(context.stocks().getStocks());
        buyStock.modifyStocks(user.getPortofolio(), stockName, quantity,
                user.getPricingStrategy(), recommendations.getRecommendedStockList());
    }
}

class RecommendStocksCommand implements Command {
    @Override
    public void execute(String[] args, BankContext context) {
        new RecommendStock(context.stocks().getStocks()).performAction(context.stocks().getStocks());
    }
}
