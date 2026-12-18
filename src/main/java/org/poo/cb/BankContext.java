package org.poo.cb;

import org.poo.cb.fraud.AlertLog;
import org.poo.cb.fraud.FraudDetectionService;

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
    private final FraudDetectionService fraudDetection;
    private final AlertLog alertLog;

    BankContext(Users users, ExchangeRateProvider exchangeRates, StockCollection stocks, Clock clock,
                FraudDetectionService fraudDetection, AlertLog alertLog) {
        this.users = users;
        this.exchangeRates = exchangeRates;
        this.stocks = stocks;
        this.clock = clock;
        this.fraudDetection = fraudDetection;
        this.alertLog = alertLog;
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

    FraudDetectionService fraudDetection() {
        return fraudDetection;
    }

    AlertLog alertLog() {
        return alertLog;
    }
}
