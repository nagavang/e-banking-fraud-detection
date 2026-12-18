package org.poo.cb;

import java.util.TreeMap;

// Strategy Pattern
public interface Stocks {
    void performAction(TreeMap<String, Stock> stockCollection);
}
