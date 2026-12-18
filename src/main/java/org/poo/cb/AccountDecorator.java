package org.poo.cb;

/**
 * Base Decorator: forwards every call to the wrapped account.
 *
 * exchangeMoney is deliberately NOT forwarded: the default template method
 * from {@link Account} runs on the decorator, so it calls the decorator's
 * own calculateExchangeFee hook while balance changes still reach the
 * wrapped account.
 */
abstract class AccountDecorator implements Account {
    protected final Account wrapped;

    protected AccountDecorator(Account wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public String getAccountType() {
        return wrapped.getAccountType();
    }

    @Override
    public double getMoney() {
        return wrapped.getMoney();
    }

    @Override
    public void addMoney(double money) {
        wrapped.addMoney(money);
    }

    @Override
    public double calculateExchangeFee(double wishedAmount) {
        return wrapped.calculateExchangeFee(wishedAmount);
    }

    Account unwrap() {
        return wrapped;
    }
}
