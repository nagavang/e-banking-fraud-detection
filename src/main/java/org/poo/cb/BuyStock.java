package org.poo.cb;

import org.jetbrains.annotations.NotNull;
import java.util.List;
import java.util.TreeMap;

// Strategy Pattern
class BuyStock implements Stocks {
    private final String stockName;
    private Double latestPrice;

    public BuyStock(String stockName) {
        this.stockName = stockName;
    }

    public String getStockName() {
        return stockName;
    }

    public Double getLatestPrice() {
        return latestPrice;
    }

    public void setLatestPrice(Double latestPrice) {
        this.latestPrice = latestPrice;
    }

    public void modifyStocks(@NotNull Portofolio portofolio, String stockName, Double quantity,
                             @NotNull StockPricingStrategy pricing, List<String> recommendedStockList) throws Exceptions {
        Account account = portofolio.getAccount("USD");

        if (account.getMoney() < quantity * getLatestPrice()) {
            throw new Exceptions.InsufficientFundsForStocks("Insufficient amount in account for buying stock");
        }
        account.addMoney(-pricing.totalPrice(stockName, getLatestPrice(), quantity, recommendedStockList));
        // Fixed: the original added the stocks to the portfolio before the funds check,
        // so a user without money still received the shares.
        portofolio.addStock(stockName, quantity);
    }

    @Override
    public void performAction(@NotNull TreeMap<String, Stock> stockCollection) {
        String stockName = getStockName();
        Double latestPrice = stockCollection.get(stockName).getLatestPrice();
        setLatestPrice(latestPrice);
    }
}
