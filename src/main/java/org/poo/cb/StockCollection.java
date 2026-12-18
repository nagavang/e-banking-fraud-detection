package org.poo.cb;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.Date;
import java.util.TreeMap;

/** All stocks loaded from the CSV file. */
class StockCollection {
    private final TreeMap<String, Stock> stocks;

    public StockCollection() {
        this.stocks = new TreeMap<>();
    }

    public TreeMap<String, Stock> getStocks() {
        return stocks;
    }

    public void addStock(Stock stock) {
        stocks.put(stock.getCompany(), stock);
    }

    public void setStockPricesFromFile(String fileName) {
        try (BufferedReader br = new BufferedReader(new FileReader("src/main/resources/" + fileName))) {
            String line = br.readLine();

            //Getting the dates
            String[] vars = line.split(",");
            Date[] dates = new Date[vars.length - 1];
            for (int i = 1; i < vars.length; i++) {
                dates[i - 1] = Stock.sdf.parse(vars[i].split(" ")[0]);
            }
            line = br.readLine();

            while(line != null) {
                vars = line.split(",");
                TreeMap<Date, Double> stockPrices = new TreeMap<>();
                for (int i = 1; i < vars.length; i++) {
                    stockPrices.put(dates[i - 1], Double.parseDouble(vars[i]));
                }
                Stock stock = new Stock(vars[0], stockPrices);
                addStock(stock);

                line = br.readLine();
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

    }
}
