package org.poo.cb;

/**
 * Concrete Decorator: a premium user pays no exchange fee.
 *
 * In the original project this was a boolean statusPremium passed through
 * Portofolio into every account method. Now an existing account is wrapped
 * at the moment the user buys premium, and no other class needs to know.
 */
class PremiumAccount extends AccountDecorator {

    PremiumAccount(Account wrapped) {
        super(wrapped);
    }

    @Override
    public double calculateExchangeFee(double wishedAmount) {
        return 0;
    }
}
