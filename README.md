# SFT6212 - Design Patterns - Topic 23: Online Banking and Fraud Detection System

Student: Aybar Janbirov, SIS-2412 CS. Instructor: Olimjon Baimuratov.

A console e-banking application in Java, refactored with 10 design patterns (creational, structural and behavioral) and extended with a fraud detection module that checks every money transfer.

- Project report: [Word](docs/JanbirovAybar_Report.docx)
- Presentation: [PDF](docs/JanbirovAybar_Presentation.pdf)
- Video: [Watch on YouTube](https://youtu.be/_gCFwJupHwE)

[![Watch the project defense on YouTube](https://img.youtube.com/vi/_gCFwJupHwE/hqdefault.jpg)](https://youtu.be/_gCFwJupHwE)

Based on the open-source project [robertpaulp/e-banking-system](https://github.com/robertpaulp/e-banking-system)
(a console e-banking application in Java). The original version is kept in git under the tag `original`;
all changes can be seen with `git diff original`.

## How to run

Requires Java 17 or newer.

- IntelliJ IDEA: File > Open > project folder, wait for the Gradle import, then run `Main` or the tests.
- Terminal: `./gradlew test` (Windows: `gradlew.bat test`).
- Run the program:
  `./gradlew run --args="common/exchangeRates.csv testFraud/stockValues.csv testFraud/commands.txt"`

Arguments are resolved relative to `src/main/resources`.

## Commands

| Command | Description |
|---|---|
| `CREATE USER <email> <firstname> <lastname> <address>` | create a user |
| `ADD FRIEND <email> <friendEmail>` | add a friend (money can only be sent to friends) |
| `LIST USER <email>` | show user data |
| `ADD ACCOUNT <email> <currency>` | open an account: USD, EUR, GBP, JPY, CAD |
| `ADD MONEY <email> <currency> <amount>` | deposit money |
| `EXCHANGE MONEY <email> <from> <to> <amount>` | exchange currency (1% fee if more than 50% of the balance) |
| `TRANSFER MONEY <email> <friendEmail> <currency> <amount>` | transfer to a friend, checked by fraud detection |
| `LIST PORTFOLIO <email>` | show accounts and stocks |
| `BUY STOCKS <email> <company> <quantity>` | buy stocks from the USD account |
| `RECOMMEND STOCKS` | recommendations based on the SMA(5) / SMA(10) crossover |
| `BUY PREMIUM <email>` | premium for 100 USD: no exchange fee, 5% discount on recommended stocks |
| `LIST ALERTS <email>` | new: suspicious transfers of the user |

## Design patterns

| Group | Pattern | Where | Problem it solves |
|---|---|---|---|
| Creational | Singleton | `Users` | one user registry; the constructor is now private (it was public in the original) |
| | Factory (Simple Factory with a registry) | `AccountFactory` | replaces the switch over currencies; a new currency is one line |
| | Builder | `fraud/Transaction` | a 6-field transaction is created in a readable way and validated before it exists |
| Structural | Decorator | `Account`, `AccountDecorator`, `PremiumAccount` | premium is switched on at runtime, without a `statusPremium` flag passed through the code |
| | Adapter | `NationalBankRatesAdapter` | an external rate source (quotes in KZT) replaces the CSV without changes elsewhere |
| Behavioral | Command | `Command`, `CommandRegistry`, `CommandInvoker` | one command = one class; a new command = a new class + one registration line |
| | Strategy | `StockPricingStrategy`, `StandardPricing`, `PremiumPricing` | different stock pricing rules without if/else |
| | Template Method | `Account.exchangeMoney` + hook `calculateExchangeFee` | the exchange algorithm lives in one place, the fee is overridable |
| | Chain of Responsibility | `fraud/FraudRule` and its rules | fraud rules are added, removed and reordered independently |
| | Observer | `FraudDetectionService`, `FraudAlertListener`, `AlertLog`, `EmailAlertNotifier` | alerts about suspicious transfers without tight coupling to receivers |

## Fraud detection (package `org.poo.cb.fraud`)

Default rule chain (order matters: the first rule that fires decides):

1. `BlacklistRule`: sender or receiver is blacklisted, BLOCK
2. `AmountLimitRule`: transfer above 50,000 USD after conversion, BLOCK
3. `VelocityRule`: more than 5 transfers per minute, REVIEW
4. `BalanceDrainRule`: transfer above 90% of the balance, REVIEW

BLOCK cancels the transfer; REVIEW lets it through but notifies the subscribers.
Example scenario: `src/main/resources/testFraud/commands.txt`.

## Fixed compared to the original

- 5 identical classes `USDAccount`, `EURAccount`, ... with a copy of `exchangeMoney` replaced by one `BasicAccount`.
- Buying stocks without enough money still added the stocks to the portfolio.
- Every error was printed twice: the exception constructor printed its own message.
- An empty line in the command file broke parsing of the whole file.
- After an unknown command, the previous command was executed again.
- Amounts were formatted with the system locale: on Windows with Russian or Kazakh settings the output was `1000,00` instead of `1000.00`, and the tests failed.
- The Singleton constructor was public.
- `RecommendStock` extended `StockCollection` for no reason; the unused class `Actions` was removed.
- The build was simplified to plain Java (Kotlin plugin and foojay removed).

The original tests compared the output only up to the first non-JSON line, so they did not catch these bugs.
The new `ReferenceOutputTest` checks the whole output against the reference files: 7 of the 9 original
scenarios match exactly (the original project matched 3 of 9), plus the new `testFraud`. `test8` is excluded:
its reference output contradicts the SMA rule from the assignment on the data in `test8/stockValues.csv`.

## Tests

- `TestEBankingApp`: the original tests, unchanged
- `ReferenceOutputTest`: strict comparison of the output with the reference files
- `PatternsTest`: Factory, Singleton, Decorator, Template Method, Strategy, Adapter, Command
- `fraud/FraudDetectionTest`: Builder, rules, chain order, Observer
