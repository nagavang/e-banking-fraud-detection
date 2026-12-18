# e-Banking System with Fraud Detection

Учебный проект по курсу проектирования ПО (паттерны проектирования).
Тема: Online Banking and Fraud Detection System.

Основа: открытый проект [robertpaulp/e-banking-system](https://github.com/robertpaulp/e-banking-system)
(консольный e-banking на Java). Исходная версия сохранена в git под тегом `original`,
все изменения видны командой `git diff original`.

## Запуск

Нужна Java 17 или новее.

- IntelliJ IDEA: File > Open > папка проекта, дождаться импорта Gradle, запустить `Main` или тесты.
- Терминал: `./gradlew test` (Windows: `gradlew.bat test`).
- Пример запуска программы:
  `./gradlew run --args="common/exchangeRates.csv testFraud/stockValues.csv testFraud/commands.txt"`

Аргументы читаются относительно `src/main/resources`.

## Команды

| Команда | Что делает |
|---|---|
| `CREATE USER <email> <имя> <фамилия> <адрес>` | создать пользователя |
| `ADD FRIEND <email> <emailДруга>` | добавить друга (переводы только друзьям) |
| `LIST USER <email>` | данные пользователя |
| `ADD ACCOUNT <email> <валюта>` | открыть счёт: USD, EUR, GBP, JPY, CAD |
| `ADD MONEY <email> <валюта> <сумма>` | пополнить счёт |
| `EXCHANGE MONEY <email> <из> <в> <сумма>` | обмен валют (1% комиссии, если больше 50% баланса) |
| `TRANSFER MONEY <email> <emailДруга> <валюта> <сумма>` | перевод другу, проходит антифрод |
| `LIST PORTFOLIO <email>` | счета и акции |
| `BUY STOCKS <email> <компания> <кол-во>` | купить акции со счёта USD |
| `RECOMMEND STOCKS` | рекомендации по пересечению SMA(5) и SMA(10) |
| `BUY PREMIUM <email>` | премиум за 100 USD: без комиссии за обмен, скидка 5% на рекомендованные акции |
| `LIST ALERTS <email>` | новая: подозрительные переводы пользователя |

## Паттерны проектирования

| Группа | Паттерн | Где | Какую проблему решает |
|---|---|---|---|
| Порождающие | Singleton | `Users` | один реестр пользователей; конструктор сделан private (в оригинале был public) |
| | Factory (Simple Factory с реестром) | `AccountFactory` | заменил switch по валютам; новая валюта добавляется одной строкой |
| | Builder | `fraud/Transaction` | транзакция из 6 полей создаётся читаемо и проверяется до создания |
| Структурные | Decorator | `Account`, `AccountDecorator`, `PremiumAccount` | премиум включается во время работы, без флага `statusPremium` по всему коду |
| | Adapter | `NationalBankRatesAdapter` | внешний источник курсов (котировки в тенге) подключается вместо CSV без изменений в остальном коде |
| Поведенческие | Command | `Command`, `CommandRegistry`, `CommandInvoker` | одна команда = один класс; новая команда = новый класс + одна строка регистрации |
| | Strategy | `StockPricingStrategy`, `StandardPricing`, `PremiumPricing` | разные правила цены акций без if/else |
| | Template Method | `Account.exchangeMoney` + хук `calculateExchangeFee` | алгоритм обмена в одном месте, комиссия переопределяется |
| | Chain of Responsibility | `fraud/FraudRule` и правила | правила антифрода подключаются, отключаются и переставляются независимо |
| | Observer | `FraudDetectionService`, `FraudAlertListener`, `AlertLog`, `EmailAlertNotifier` | уведомления о подозрительных переводах без жёсткой связи с получателями |

## Антифрод (пакет `org.poo.cb.fraud`)

Цепочка правил по умолчанию (порядок важен: первое сработавшее правило решает):

1. `BlacklistRule`: отправитель или получатель в чёрном списке, BLOCK
2. `AmountLimitRule`: перевод больше 50 000 USD в пересчёте по курсу, BLOCK
3. `VelocityRule`: больше 5 переводов за минуту, REVIEW
4. `BalanceDrainRule`: перевод больше 90% баланса, REVIEW

BLOCK отменяет перевод, REVIEW пропускает перевод, но оповещает подписчиков.
Пример сценария: `src/main/resources/testFraud/commands.txt`.

## Что исправлено по сравнению с оригиналом

- 5 одинаковых классов `USDAccount`, `EURAccount`, ... с копией метода `exchangeMoney` заменены одним `BasicAccount`.
- Покупка акций без денег всё равно добавляла акции в портфель.
- Каждая ошибка печаталась дважды: конструктор исключения сам печатал сообщение.
- Пустая строка в файле команд роняла разбор всего файла.
- После неизвестной команды повторно выполнялась предыдущая.
- Суммы печатались по локали системы: на Windows с русскими или казахскими настройками выходило `1000,00` вместо `1000.00`, и тесты падали.
- Конструктор Singleton был public.
- `RecommendStock` наследовал `StockCollection` без причины; удалён неиспользуемый класс `Actions`.
- Сборка упрощена до чистой Java (убраны Kotlin-плагин и foojay).

Исходные тесты сравнивали вывод только до первой не-JSON строки, поэтому эти ошибки не ловили.
Новый `ReferenceOutputTest` сверяет весь вывод с эталонами: совпадают 7 наборов из 9 исходных
(у оригинала было 3 из 9) плюс новый `testFraud`. `test8` не включён: его эталон противоречит
правилу SMA из задания на данных `test8/stockValues.csv`.

## Тесты

- `TestEBankingApp`: исходные тесты, без изменений
- `ReferenceOutputTest`: строгая сверка вывода с эталонами
- `PatternsTest`: фабрика, Singleton, Decorator, Template Method, Strategy, Adapter, Command
- `fraud/FraudDetectionTest`: Builder, правила, порядок цепочки, Observer
