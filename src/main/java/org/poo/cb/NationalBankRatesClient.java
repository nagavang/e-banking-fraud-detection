package org.poo.cb;

import java.util.HashMap;
import java.util.Map;

/**
 * Adaptee: imitation of an external rates service with an interface that
 * does not match {@link ExchangeRateProvider}. Like the National Bank of
 * Kazakhstan feed, it quotes every currency in tenge (KZT per 1 unit).
 *
 * In a real system this class would do an HTTP call; here the quotes are
 * passed in so the adapter can be tested without a network.
 */
public class NationalBankRatesClient {
    private final Map<String, Double> kztQuotes;

    public NationalBankRatesClient(Map<String, Double> kztQuotes) {
        this.kztQuotes = new HashMap<>(kztQuotes);
    }

    /** @return price of one unit of each currency in KZT */
    public Map<String, Double> fetchQuotesInKzt() {
        return new HashMap<>(kztQuotes);
    }
}
