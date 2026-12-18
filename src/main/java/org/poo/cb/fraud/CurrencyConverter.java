package org.poo.cb.fraud;

/**
 * What the fraud module needs from the bank's exchange rates. A small
 * interface owned by the fraud package keeps it independent from the rest
 * of the application (Dependency Inversion, Interface Segregation).
 */
@FunctionalInterface
public interface CurrencyConverter {
    double toUsd(String currency, double amount);
}
