package org.poo.cb;

import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.Locale;

public class Portofolio {
    private final HashMap<String, Account> accounts = new HashMap<>();
    private final TreeMap<String, Double> stocks = new TreeMap<>();
    private boolean premium = false;

    public Portofolio() {
    }

    public void addAccount(String currency) throws Exceptions {
        if (accounts.containsKey(currency)) {
            throw new Exceptions.AccountAlreadyExists("Account with " + currency + " already exists\n");
        }
        Account account = AccountFactory.create(currency);
        accounts.put(currency, premium ? new PremiumAccount(account) : account);
    }

    /** Wraps every account in the PremiumAccount decorator, now and for accounts opened later. */
    public void upgradeToPremium() {
        premium = true;
        accounts.replaceAll((currency, account) ->
                account instanceof PremiumAccount ? account : new PremiumAccount(account));
    }

    public Account getAccount(String currency) {
        return accounts.get(currency);
    }

    public void addMoney(double money, String currency) {
        accounts.get(currency).addMoney(money);
    }

    public void exchangeMoney(double money, String currency, String currencyTo,
                              @NotNull ExchangeRateProvider exchangeRates) throws Exceptions {
        Account giveAccount = getAccount(currency);
        Account receiveAccount = getAccount(currencyTo);
        double exchangeRate = exchangeRates.getExchangeRate(currencyTo, currency);

        if (giveAccount == null) {
            throw new IllegalStateException("Couldn't find the currency account");
        }
        if (receiveAccount == null) {
            throw new IllegalStateException("Couldn't find the currencyTo account");
        }

        giveAccount.exchangeMoney(money, receiveAccount, exchangeRate);
    }

    public String listPortfolio() {
        StringBuilder output = new StringBuilder("{\"stocks\":[");
        String separator = "";
        for (Map.Entry<String, Double> entry : stocks.entrySet()) {
            output.append(separator)
                  .append("{\"stockName\":\"").append(entry.getKey())
                  .append("\",\"amount\":").append(entry.getValue().intValue()).append("}");
            separator = ",";
        }
        output.append("],\"accounts\":[");

        separator = "";
        // Locale.ROOT: amounts must always use a dot ("1000.00"), even on a computer
        // with Russian or Kazakh regional settings, where %.2f gives "1000,00".
        for (String currency : AccountFactory.supportedCurrencies()) {
            Account account = accounts.get(currency);
            if (account != null) {
                output.append(separator)
                      .append("{\"currencyName\":\"").append(currency)
                      .append("\",\"amount\":\"").append(String.format(Locale.ROOT, "%.2f", account.getMoney())).append("\"}");
                separator = ",";
            }
        }
        output.append("]}\n");
        return output.toString();
    }

    /** Checks a transfer without moving money. Used before the fraud check. */
    public void validateTransfer(double money, @NotNull Account userAccount, Account friendAccount,
                                 String friendEmail) throws Exceptions {
        if (userAccount.getMoney() < money) {
            throw new Exceptions.InsufficientFundsForTransfer(
                    "Insufficient amount in account " + userAccount.getAccountType() + " for transfer\n");
        }
        if (friendAccount == null) {
            throw new Exceptions.InvalidTransfer("You are not allowed to transfer money to " + friendEmail);
        }
    }

    public void transferMoney(double money, @NotNull Account userAccount, Account friendAccount,
                              String friendEmail) throws Exceptions {
        validateTransfer(money, userAccount, friendAccount, friendEmail);
        userAccount.addMoney(-money);
        friendAccount.addMoney(money);
    }

    public void addStock(String stockName, Double quantity) {
        stocks.merge(stockName, quantity, Double::sum);
    }
}
