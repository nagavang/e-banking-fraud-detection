package org.poo.cb;

import org.jetbrains.annotations.NotNull;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.TreeMap;

// Strategy Pattern
class RecommendStock implements Stocks {
    private ArrayList<String> recommendedStockList = new ArrayList<>();

    public RecommendStock(@NotNull TreeMap<String, Stock> stockCollection) {
        ArrayList<String> recommendedStockList = new ArrayList<>();

        for (Stock stock : stockCollection.values()) {
            Double sma5 = calculateSMA(stock.getStockPrices(), 5);
            Double sma20 = calculateSMA(stock.getStockPrices(), 10);

            if (sma5 > sma20)
                recommendedStockList.add(stock.getCompany());
        }
        recommendedStockList.sort(Comparator.reverseOrder());
        setRecommendedStockList(recommendedStockList);
    }

    public ArrayList<String> getRecommendedStockList() {
        return recommendedStockList;
    }

    public void setRecommendedStockList(ArrayList<String> recommendedStockList) {
        this.recommendedStockList = recommendedStockList;
    }

    @NotNull
    private Double calculateSMA(@NotNull TreeMap<Date, Double> stockPrices, int days) {
        double sum = 0;

        for(int i = stockPrices.size() - 1; i >= stockPrices.size() - days; i--) {
            sum += stockPrices.get(stockPrices.keySet().toArray()[i]);
        }

        return sum / days;
    }

    @Override
    public void performAction(@NotNull TreeMap<String, Stock> stockCollection) {
        StringBuilder recommendedStock = new StringBuilder();
        for (String stock : getRecommendedStockList()) {
            recommendedStock.append("\"").append(stock).append("\",");
        }

        String output = "{\"stocksToBuy\":[" + recommendedStock.substring(0, recommendedStock.length() - 1) + "]}";
        System.out.println(output);
    }
}
