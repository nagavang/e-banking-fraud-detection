package org.poo.cb;

import java.time.Clock;

/**
 * Everything a command needs, passed as one object instead of a growing
 * list of parameters (the original execute() took four arguments and each
 * new dependency changed every command's signature).
 */
final class BankContext {
    private final Users users;
    private final ExchangeRateProvider exchangeRates;
    private final StockCollection stocks;
    private final Clock clock;

    BankContext(Users users, ExchangeRateProvider exchangeRates, StockCollection stocks, Clock clock) {
        this.users = users;
        this.exchangeRates = exchangeRates;
        this.stocks = stocks;
        this.clock = clock;
    }

    Users users() {
        return users;
    }

    ExchangeRateProvider exchangeRates() {
        return exchangeRates;
    }

    StockCollection stocks() {
        return stocks;
    }

    Clock clock() {
        return clock;
    }
}
