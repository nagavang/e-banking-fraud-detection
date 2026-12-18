package org.poo.cb;

import java.util.List;

/** Regular users pay the market price. */
class StandardPricing implements StockPricingStrategy {
    @Override
    public double totalPrice(String stockName, double unitPrice, double quantity, List<String> recommendedStocks) {
        return quantity * unitPrice;
    }
}
