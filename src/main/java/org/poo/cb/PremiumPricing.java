package org.poo.cb;

import java.util.List;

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
