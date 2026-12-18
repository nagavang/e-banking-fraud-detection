package org.poo.cb;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Factory (Simple Factory with a registry).
 *
 * Replaces the switch over currency codes that lived in Portofolio.addAccount.
 * A new currency is added with one register(...) call instead of a new class,
 * a new switch case and a new entry in the listing code (Open/Closed).
 */
final class AccountFactory {
    private static final Map<String, Supplier<Account>> REGISTRY = new LinkedHashMap<>();

    static {
        // Order matters: LIST PORTFOLIO prints accounts in this order.
        for (String currency : new String[]{"USD", "EUR", "GBP", "JPY", "CAD"}) {
            register(currency, () -> new BasicAccount(currency));
        }
    }

    private AccountFactory() {
    }

    static void register(String currency, Supplier<Account> creator) {
        REGISTRY.put(currency, creator);
    }

    /** Removes a currency; used by tests so a registration does not leak into other tests. */
    static void unregister(String currency) {
        REGISTRY.remove(currency);
    }

    static Account create(String currency) {
        Supplier<Account> creator = REGISTRY.get(currency);
        if (creator == null) {
            throw new IllegalArgumentException("Currency not found\n");
        }
        return creator.get();
    }

    static Set<String> supportedCurrencies() {
        return Collections.unmodifiableSet(REGISTRY.keySet());
    }
}
