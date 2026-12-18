package org.poo.cb;

import org.jetbrains.annotations.NotNull;

/**
 * Bank account in one currency.
 *
 * Patterns:
 *  - Decorator: this is the Component interface. {@link BasicAccount} is the
 *    concrete component, {@link AccountDecorator} / {@link PremiumAccount}
 *    add behaviour at runtime without subclassing.
 *  - Template Method: {@link #exchangeMoney} fixes the steps of a currency
 *    exchange; the fee step is the hook {@link #calculateExchangeFee}.
 */
public interface Account {

    String getAccountType();

    double getMoney();

    void addMoney(double money);

    /**
     * Hook of the template method: fee charged for exchanging
     * {@code wishedAmount} units of this account's currency.
     */
    double calculateExchangeFee(double wishedAmount);

    /**
     * Template method. Exchanges money into {@code target}.
     *
     * @param money        amount the target account must receive (target currency)
     * @param target       account that receives the money
     * @param exchangeRate units of this account's currency per 1 unit of target currency
     */
    default void exchangeMoney(double money, @NotNull Account target, double exchangeRate) throws Exceptions {
        double wishedAmount = money * exchangeRate;
        if (wishedAmount > getMoney()) {
            throw new Exceptions.InsufficientFundsForExchange(
                    "Insufficient amount in account " + getAccountType() + " for exchange\n");
        }
        double fee = calculateExchangeFee(wishedAmount);
        addMoney(-fee);
        addMoney(-wishedAmount);
        target.addMoney(money);
    }
}
