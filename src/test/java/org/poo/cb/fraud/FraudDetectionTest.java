package org.poo.cb.fraud;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Builder, Chain of Responsibility and Observer of the fraud module. */
public class FraudDetectionTest {
    private static final Instant NOW = Instant.parse("2026-12-18T10:00:00Z");
    private static final CurrencyConverter SAME_AS_USD = (currency, amount) -> amount;

    private Transaction transfer(String from, String to, double amount, double balance, Instant at) {
        return Transaction.builder()
                .sender(from).receiver(to).currency("USD")
                .amount(amount).senderBalance(balance).timestamp(at)
                .build();
    }

    // ---------- Builder ----------

    @Test
    public void builderCreatesTransaction() {
        Transaction t = transfer("a@x.kz", "b@x.kz", 100, 1000, NOW);
        assertEquals("a@x.kz", t.getSenderEmail());
        assertEquals(100.0, t.getAmount(), 1e-9);
        assertEquals(NOW, t.getTimestamp());
    }

    @Test
    public void builderRejectsInvalidTransaction() {
        assertThrows(IllegalArgumentException.class,
                () -> Transaction.builder().sender("a").receiver("b").currency("USD").amount(-5).build());
        assertThrows(NullPointerException.class,
                () -> Transaction.builder().receiver("b").currency("USD").amount(5).build());
    }

    // ---------- single rules ----------

    @Test
    public void blacklistBlocksSenderAndReceiver() {
        FraudRule rule = new BlacklistRule(Set.of("bad@x.kz"));
        TransactionHistory h = new TransactionHistory();
        assertEquals(Decision.BLOCK, rule.check(transfer("bad@x.kz", "b@x.kz", 1, 100, NOW), h).decision());
        assertEquals(Decision.BLOCK, rule.check(transfer("a@x.kz", "bad@x.kz", 1, 100, NOW), h).decision());
        assertEquals(Decision.ALLOW, rule.check(transfer("a@x.kz", "b@x.kz", 1, 100, NOW), h).decision());
    }

    @Test
    public void amountLimitUsesConvertedValue() {
        CurrencyConverter eurToUsd = (currency, amount) -> amount * 1.1;
        FraudRule rule = new AmountLimitRule(1000, eurToUsd);
        TransactionHistory h = new TransactionHistory();
        assertEquals(Decision.ALLOW, rule.check(transfer("a", "b", 900, 5000, NOW), h).decision());   // 990 USD
        assertEquals(Decision.BLOCK, rule.check(transfer("a", "b", 950, 5000, NOW), h).decision());   // 1045 USD
    }

    @Test
    public void velocityCountsOnlyTransfersInsideWindow() {
        FraudRule rule = new VelocityRule(3, Duration.ofMinutes(1));
        TransactionHistory h = new TransactionHistory();
        h.record(transfer("a", "b", 1, 100, NOW.minusSeconds(120))); // outside the window
        h.record(transfer("a", "b", 1, 100, NOW.minusSeconds(30)));
        h.record(transfer("a", "b", 1, 100, NOW.minusSeconds(20)));
        assertEquals(Decision.ALLOW, rule.check(transfer("a", "b", 1, 100, NOW), h).decision());
        h.record(transfer("a", "b", 1, 100, NOW.minusSeconds(10)));
        assertEquals(Decision.REVIEW, rule.check(transfer("a", "b", 1, 100, NOW), h).decision());
        assertEquals(Decision.ALLOW, rule.check(transfer("other", "b", 1, 100, NOW), h).decision());
    }

    @Test
    public void balanceDrainFlagsAlmostWholeBalance() {
        FraudRule rule = new BalanceDrainRule(0.9);
        TransactionHistory h = new TransactionHistory();
        assertEquals(Decision.ALLOW, rule.check(transfer("a", "b", 900, 1000, NOW), h).decision());
        assertEquals(Decision.REVIEW, rule.check(transfer("a", "b", 901, 1000, NOW), h).decision());
    }

    // ---------- Chain of Responsibility ----------

    @Test
    public void chainPassesCleanTransactionThroughAllRules() {
        FraudDetectionService service = FraudDetectionService.withDefaultRules(SAME_AS_USD);
        assertEquals(FraudCheckResult.allow(), service.check(transfer("a", "b", 100, 1000, NOW)));
    }

    @Test
    public void firstMatchingRuleWinsSoBlockRulesGoFirst() {
        // 60 000 of a 60 000 balance matches both AmountLimit (BLOCK) and BalanceDrain (REVIEW)
        FraudDetectionService service = FraudDetectionService.withDefaultRules(SAME_AS_USD);
        FraudCheckResult result = service.check(transfer("a", "b", 60_000, 60_000, NOW));
        assertEquals(Decision.BLOCK, result.decision());
        assertEquals("AmountLimitRule", result.ruleName());
    }

    @Test
    public void reversedOrderGivesWeakerDecision() {
        FraudRule chain = new BalanceDrainRule(0.9);
        chain.linkWith(new AmountLimitRule(50_000, SAME_AS_USD));
        FraudCheckResult result = chain.check(transfer("a", "b", 60_000, 60_000, NOW), new TransactionHistory());
        assertEquals(Decision.REVIEW, result.decision()); // this is why order matters
    }

    @Test
    public void newRuleIsAddedWithoutChangingOtherRules() {
        FraudRule nightRule = new FraudRule() {
            @Override
            protected FraudCheckResult evaluate(Transaction t, TransactionHistory h) {
                int hour = t.getTimestamp().atZone(java.time.ZoneOffset.UTC).getHour();
                return hour < 6 ? flag(Decision.REVIEW, "night transfer") : FraudCheckResult.allow();
            }
        };
        FraudRule chain = new BlacklistRule(Set.of());
        chain.linkWith(nightRule);
        TransactionHistory h = new TransactionHistory();
        assertEquals(Decision.REVIEW,
                chain.check(transfer("a", "b", 1, 100, Instant.parse("2026-12-18T03:00:00Z")), h).decision());
        assertEquals(Decision.ALLOW, chain.check(transfer("a", "b", 1, 100, NOW), h).decision());
    }

    // ---------- Observer ----------

    @Test
    public void listenersAreNotifiedOnlyAboutSuspiciousTransfers() {
        FraudDetectionService service = FraudDetectionService.withDefaultRules(SAME_AS_USD);
        List<FraudCheckResult> received = new ArrayList<>();
        AlertLog log = new AlertLog();
        service.subscribe((t, r) -> received.add(r));
        service.subscribe(log);

        service.check(transfer("a", "b", 100, 1000, NOW));      // clean
        service.check(transfer("a", "b", 950, 1000, NOW));      // REVIEW
        service.check(transfer("a", "b", 70_000, 90_000, NOW)); // BLOCK

        assertEquals(2, received.size());
        assertEquals(Decision.REVIEW, received.get(0).decision());
        assertEquals(Decision.BLOCK, received.get(1).decision());
        assertEquals(2, log.alertsFor("a").size());
        assertTrue(log.alertsFor("b").isEmpty());
    }

    @Test
    public void unsubscribedListenerGetsNothing() {
        FraudDetectionService service = FraudDetectionService.withDefaultRules(SAME_AS_USD);
        AlertLog log = new AlertLog();
        service.subscribe(log);
        service.unsubscribe(log);
        service.check(transfer("a", "b", 950, 1000, NOW));
        assertEquals(0, log.size());
    }

    @Test
    public void onlyCompletedTransfersCountForVelocity() {
        FraudDetectionService service = FraudDetectionService.withDefaultRules(SAME_AS_USD);
        for (int i = 0; i < 10; i++) {
            service.check(transfer("a", "b", 1, 1000, NOW)); // checked but never recorded
        }
        assertEquals(Decision.ALLOW, service.check(transfer("a", "b", 1, 1000, NOW)).decision());
        for (int i = 0; i < 5; i++) {
            service.recordCompleted(transfer("a", "b", 1, 1000, NOW));
        }
        assertEquals(Decision.REVIEW, service.check(transfer("a", "b", 1, 1000, NOW)).decision());
    }
}
