package org.poo.cb;

/**
 * Target interface for exchange rates (Dependency Inversion).
 *
 * Portofolio and the fraud module depend on this abstraction, not on the
 * CSV reader, so the rate source can be swapped (CSV file, external API
 * through {@link NationalBankRatesAdapter}, a stub in tests).
 */
public interface ExchangeRateProvider {
    /**
     * @return how many units of {@code currencyTo} one unit of {@code currency} costs
     */
    double getExchangeRate(String currency, String currencyTo);
}
