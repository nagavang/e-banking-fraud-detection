package org.poo.cb;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TreeMap;

/** Price history of one company. */
class Stock {
    public static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    private String company;
    private TreeMap<Date, Double> stockPrices;

    public Stock(String company, TreeMap<Date, Double> stockPrices) {
        this.company = company;
        this.stockPrices = stockPrices;
    }

    public String getCompany() {
        return company;
    }

    public TreeMap<Date, Double> getStockPrices() {
        return stockPrices;
    }

    public Double getLatestPrice() {
        return stockPrices.lastEntry().getValue();
    }
}
