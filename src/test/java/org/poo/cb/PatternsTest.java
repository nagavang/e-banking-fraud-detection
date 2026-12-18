package org.poo.cb;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for the creational and structural patterns of the core bank. */
public class PatternsTest {

    // ---------- Factory ----------

    @Test
    public void factoryCreatesAccountInRequestedCurrency() {
        Account account = AccountFactory.create("EUR");
        assertEquals("EUR", account.getAccountType());
        assertEquals(0.0, account.getMoney(), 1e-9);
    }

    @Test
    public void factoryRejectsUnknownCurrency() {
        assertThrows(IllegalArgumentException.class, () -> AccountFactory.create("XYZ"));
    }

    @Test
    public void newCurrencyNeedsOnlyOneRegistration() throws Exceptions {
        AccountFactory.register("KZT", () -> new BasicAccount("KZT"));
        try {
            Portofolio portofolio = new Portofolio();
            portofolio.addAccount("KZT");
            assertEquals("KZT", portofolio.getAccount("KZT").getAccountType());
        } finally {
            AccountFactory.unregister("KZT"); // tests must not depend on each other's order
        }
    }

    // ---------- Singleton ----------

    @Test
    public void usersIsSingleton() {
        assertSame(Users.getInstance(), Users.getInstance());
    }

    // ---------- Template Method + Decorator ----------

    @Test
    public void regularAccountPaysFeeOnLargeExchange() throws Exceptions {
        Account usd = new BasicAccount("USD");
        Account eur = new BasicAccount("EUR");
        usd.addMoney(1000);
        usd.exchangeMoney(400, eur, 1.5); // costs 600 USD > 50 % of 1000 -> 1 % fee = 6
        assertEquals(394.0, usd.getMoney(), 1e-9);
        assertEquals(400.0, eur.getMoney(), 1e-9);
    }

    @Test
    public void noFeeOnSmallExchange() throws Exceptions {
        Account usd = new BasicAccount("USD");
        Account eur = new BasicAccount("EUR");
        usd.addMoney(1000);
        usd.exchangeMoney(100, eur, 1.5); // 150 USD < 50 %
        assertEquals(850.0, usd.getMoney(), 1e-9);
    }

    @Test
    public void premiumDecoratorRemovesFeeAndKeepsBalance() throws Exceptions {
        Account inner = new BasicAccount("USD");
        Account premium = new PremiumAccount(inner);
        Account eur = new BasicAccount("EUR");
        premium.addMoney(1000);
        assertEquals(1000.0, inner.getMoney(), 1e-9); // decorator delegates
        premium.exchangeMoney(400, eur, 1.5);
        assertEquals(400.0, premium.getMoney(), 1e-9); // 1000 - 600, no fee
        assertEquals("USD", premium.getAccountType());
    }

    @Test
    public void exchangeWithoutEnoughMoneyFails() {
        Account usd = new BasicAccount("USD");
        usd.addMoney(10);
        assertThrows(Exceptions.InsufficientFundsForExchange.class,
                () -> usd.exchangeMoney(100, new BasicAccount("EUR"), 1.0));
    }

    @Test
    public void upgradeToPremiumWrapsExistingAndFutureAccounts() throws Exceptions {
        Portofolio portofolio = new Portofolio();
        portofolio.addAccount("USD");
        portofolio.addMoney(500, "USD");
        portofolio.upgradeToPremium();
        portofolio.addAccount("EUR");
        assertInstanceOf(PremiumAccount.class, portofolio.getAccount("USD"));
        assertInstanceOf(PremiumAccount.class, portofolio.getAccount("EUR"));
        assertEquals(500.0, portofolio.getAccount("USD").getMoney(), 1e-9);
        portofolio.upgradeToPremium(); // second call must not wrap twice
        assertFalse(((PremiumAccount) portofolio.getAccount("USD")).unwrap() instanceof PremiumAccount);
    }

    // ---------- Strategy ----------

    @Test
    public void standardPricingIsMarketPrice() {
        assertEquals(1000.0, new StandardPricing().totalPrice("AAPL", 100, 10, List.of("AAPL")), 1e-9);
    }

    @Test
    public void premiumPricingDiscountsOnlyRecommendedStocks() {
        StockPricingStrategy pricing = new PremiumPricing();
        assertEquals(950.0, pricing.totalPrice("AAPL", 100, 10, List.of("AAPL")), 1e-9);
        assertEquals(1000.0, pricing.totalPrice("TSLA", 100, 10, List.of("AAPL")), 1e-9);
    }

    // ---------- Adapter ----------

    @Test
    public void adapterConvertsTengeQuotesToCrossRate() {
        NationalBankRatesClient client = new NationalBankRatesClient(Map.of("USD", 500.0, "EUR", 550.0));
        ExchangeRateProvider rates = new NationalBankRatesAdapter(client);
        assertEquals(1.1, rates.getExchangeRate("EUR", "USD"), 1e-9);
        assertEquals(500.0 / 550.0, rates.getExchangeRate("USD", "EUR"), 1e-9);
    }

    @Test
    public void adapterIsDropInReplacementForCsvRates() throws Exceptions {
        ExchangeRateProvider rates = new NationalBankRatesAdapter(
                new NationalBankRatesClient(Map.of("USD", 500.0, "EUR", 550.0)));
        Portofolio portofolio = new Portofolio();
        portofolio.addAccount("USD");
        portofolio.addAccount("EUR");
        portofolio.addMoney(1100, "USD");
        portofolio.exchangeMoney(100, "USD", "EUR", rates); // 100 EUR = 110 USD
        assertEquals(990.0, portofolio.getAccount("USD").getMoney(), 1e-9);
        assertEquals(100.0, portofolio.getAccount("EUR").getMoney(), 1e-9);
    }

    // ---------- Command ----------

    @Test
    public void registryFindsCommandsAndIgnoresUnknown() {
        CommandRegistry registry = CommandRegistry.withDefaultCommands();
        assertInstanceOf(TransferMoneyCommand.class, registry.find("TRANSFER MONEY"));
        assertInstanceOf(ListAlertsCommand.class, registry.find("LIST ALERTS"));
        assertNull(registry.find("DELETE BANK"));
    }
}
