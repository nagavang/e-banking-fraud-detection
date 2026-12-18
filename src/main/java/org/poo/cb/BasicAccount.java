package org.poo.cb;

/**
 * Concrete component of the Decorator pattern.
 *
 * Replaces the five copy-pasted classes USDAccount, EURAccount, GBPAccount,
 * JPYAccount and CADAccount of the original project: they differed only in
 * the currency code, so the currency is now a field (DRY).
 */
class BasicAccount implements Account {
    /** Exchanging more than this share of the balance costs a fee. */
    static final double LARGE_EXCHANGE_SHARE = 0.5;
    static final double LARGE_EXCHANGE_FEE_RATE = 0.01;

    private final String currency;
    private double money;

    BasicAccount(String currency) {
        this.currency = currency;
        this.money = 0;
    }

    @Override
    public String getAccountType() {
        return currency;
    }

    @Override
    public double getMoney() {
        return money;
    }

    @Override
    public void addMoney(double money) {
        this.money += money;
    }

    @Override
    public double calculateExchangeFee(double wishedAmount) {
        if (wishedAmount > money * LARGE_EXCHANGE_SHARE) {
            return wishedAmount * LARGE_EXCHANGE_FEE_RATE;
        }
        return 0;
    }
}
