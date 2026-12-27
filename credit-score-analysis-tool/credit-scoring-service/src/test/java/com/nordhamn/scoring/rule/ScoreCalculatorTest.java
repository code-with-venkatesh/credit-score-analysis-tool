package com.nordhamn.scoring.rule;

import static com.nordhamn.scoring.event.FinancialDataUpdated.RecordType.LOAN_EMI;
import static com.nordhamn.scoring.event.FinancialDataUpdated.RecordType.MISSED_PAYMENT;
import static com.nordhamn.scoring.event.FinancialDataUpdated.RecordType.SALARY;
import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import com.nordhamn.scoring.event.FinancialDataUpdated.RecordItem;
import com.nordhamn.scoring.event.FinancialDataUpdated.RecordType;
import org.junit.jupiter.api.Test;

/** Plain unit test: no Spring, no database, and a fixed date, so the result is the same every day. */
class ScoreCalculatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 15);

    private final ScoreCalculator calculator = new ScoreCalculator(
            List.of(new MissedPaymentRule(), new LoanBurdenRule(), new SteadySalaryRule(), new CreditHistoryRule()),
            Clock.fixed(Instant.parse("2026-12-15T10:00:00Z"), ZoneOffset.UTC));

    @Test
    void goodCustomerGetsTheHighestScore() {
        assertThat(calculator.calculate(customer(30, "42000", "6500", 0)).score()).isEqualTo(850);
    }

    @Test
    void eachMissedPaymentBringsTheScoreDown() {
        int one = calculator.calculate(customer(30, "42000", "6500", 1)).score();
        int two = calculator.calculate(customer(30, "42000", "6500", 2)).score();
        assertThat(two).isEqualTo(one - 40);
    }

    @Test
    void customerWithoutAnyRecordStillGetsAScore() {
        assertThat(calculator.calculate(List.of()).score()).isEqualTo(600 + 80 - 60 - 30);
    }

    private List<RecordItem> customer(int months, String salary, String emi, int missedPayments) {
        List<RecordItem> records = new ArrayList<>();
        for (int i = 1; i <= months; i++) {
            records.add(item(SALARY, salary, i));
            records.add(item(LOAN_EMI, emi, i));
        }
        for (int i = 1; i <= missedPayments; i++) {
            records.add(item(MISSED_PAYMENT, emi, i));
        }
        return records;
    }

    private RecordItem item(RecordType type, String amount, int monthsAgo) {
        return new RecordItem(type, new BigDecimal(amount), TODAY.minusMonths(monthsAgo));
    }
}
