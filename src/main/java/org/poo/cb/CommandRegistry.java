package org.poo.cb;

import java.util.HashMap;
import java.util.Map;

/** Maps the first two words of an input line to a {@link Command}. */
final class CommandRegistry {
    private final Map<String, Command> commands = new HashMap<>();

    CommandRegistry register(String name, Command command) {
        commands.put(name, command);
        return this;
    }

    Command find(String name) {
        return commands.get(name);
    }

    static CommandRegistry withDefaultCommands() {
        return new CommandRegistry()
                .register("CREATE USER", new CreateUserCommand())
                .register("ADD FRIEND", new AddFriendCommand())
                .register("LIST USER", new ListUserCommand())
                .register("BUY PREMIUM", new BuyPremiumCommand())
                .register("ADD ACCOUNT", new AddAccountCommand())
                .register("ADD MONEY", new AddMoneyCommand())
                .register("EXCHANGE MONEY", new ExchangeMoneyCommand())
                .register("TRANSFER MONEY", new TransferMoneyCommand())
                .register("LIST PORTFOLIO", new ListPortfolioCommand())
                .register("BUY STOCKS", new BuyStocksCommand())
                .register("RECOMMEND STOCKS", new RecommendStocksCommand())
                .register("LIST ALERTS", new ListAlertsCommand());
    }
}
