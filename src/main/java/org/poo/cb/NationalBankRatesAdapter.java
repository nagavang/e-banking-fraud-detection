package org.poo.cb;

import java.util.Map;

/**
 * Adapter: makes {@link NationalBankRatesClient} (quotes in KZT) usable
 * wherever the application expects an {@link ExchangeRateProvider}
 * (cross rate between two currencies). No other class has to change.
 */
public class NationalBankRatesAdapter implements ExchangeRateProvider {
    private final NationalBankRatesClient client;

    public NationalBankRatesAdapter(NationalBankRatesClient client) {
        this.client = client;
    }

    @Override
    public double getExchangeRate(String currency, String currencyTo) {
        Map<String, Double> quotes = client.fetchQuotesInKzt();
        Double from = quotes.get(currency);
        Double to = quotes.get(currencyTo);
        if (from == null || to == null) {
            throw new IllegalArgumentException("Currency not supported");
        }
        // 1 unit of currency = from KZT = from / to units of currencyTo
        return from / to;
    }
}
