package org.poo.cb;

import java.util.List;

/**
 * Strategy: how much a user pays for a stock purchase.
 *
 * In the original code the premium discount was an if/else on a boolean
 * inside BuyStock. Each pricing policy is now its own class, and the user
 * object decides which one applies.
 */
interface StockPricingStrategy {
    double totalPrice(String stockName, double unitPrice, double quantity, List<String> recommendedStocks);
}

/** Regular users pay the market price. */
class StandardPricing implements StockPricingStrategy {
    @Override
    public double totalPrice(String stockName, double unitPrice, double quantity, List<String> recommendedStocks) {
        return quantity * unitPrice;
    }
}

/** Premium users get a discount on stocks the bank recommends. */
class PremiumPricing implements StockPricingStrategy {
    static final double RECOMMENDED_DISCOUNT = 0.05;

    @Override
    public double totalPrice(String stockName, double unitPrice, double quantity, List<String> recommendedStocks) {
        if (recommendedStocks.contains(stockName)) {
            return quantity * unitPrice * (1 - RECOMMENDED_DISCOUNT);
        }
        return quantity * unitPrice;
    }
}
