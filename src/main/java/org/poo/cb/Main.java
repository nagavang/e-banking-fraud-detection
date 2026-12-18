package org.poo.cb;

import org.poo.cb.fraud.AlertLog;
import org.poo.cb.fraud.EmailAlertNotifier;
import org.poo.cb.fraud.FraudDetectionService;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.Clock;

public class Main {
    public static void main(String[] args) {
        if (args == null) {
            System.out.println("Running Main");
            return;
        }
        if (args.length != 3) {
            System.out.println("Not enough arguments");
            System.out.println("The required number of arguments is 3");
            return;
        }
        ExchangeRates exchangeRates = new ExchangeRates();
        exchangeRates.setExchangeRateFromFile(args[0]);
        StockCollection stocks = new StockCollection();
        stocks.setStockPricesFromFile(args[1]);

        // Fraud detection: amounts are compared in USD using the bank's own rates.
        FraudDetectionService fraudDetection = FraudDetectionService.withDefaultRules(
                (currency, amount) -> amount * exchangeRates.getExchangeRate(currency, "USD"));
        AlertLog alertLog = new AlertLog();
        fraudDetection.subscribe(alertLog);
        fraudDetection.subscribe(new EmailAlertNotifier("security@bank.kz", System.err));

        Users users = Users.getInstance();
        BankContext context = new BankContext(users, exchangeRates, stocks, Clock.systemDefaultZone(),
                fraudDetection, alertLog);
        CommandInvoker invoker = new CommandInvoker(CommandRegistry.withDefaultCommands(), context);

        try (BufferedReader br = new BufferedReader(new FileReader("src/main/resources/" + args[2]))) {
            String line;
            while ((line = br.readLine()) != null) {
                invoker.run(line);
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            users.resetData();
        }
    }
}
