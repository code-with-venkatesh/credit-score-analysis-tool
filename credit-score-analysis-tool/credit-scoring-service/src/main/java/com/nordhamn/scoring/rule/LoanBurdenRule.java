package com.nordhamn.scoring.rule;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

import com.nordhamn.scoring.event.FinancialDataUpdated.RecordItem;
import com.nordhamn.scoring.event.FinancialDataUpdated.RecordType;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** How much of the salary already goes into loans, for the last 6 months. */
@Component
@Order(2)
public class LoanBurdenRule implements ScoreRule {

    @Override
    public Points apply(List<RecordItem> records, LocalDate today) {
        BigDecimal salary = sum(records, RecordType.SALARY, today);
        BigDecimal emi = sum(records, RecordType.LOAN_EMI, today);
        if (salary.signum() == 0) {
            return new Points(-60, "No salary in the last 6 months");
        }
        int percent = emi.multiply(BigDecimal.valueOf(100)).divide(salary, 0, RoundingMode.HALF_UP).intValue();
        String reason = "Loans take " + percent + "% of the salary";
        if (percent < 25) return new Points(70, reason);
        if (percent <= 50) return new Points(0, reason);
        return new Points(-90, reason);
    }

    private BigDecimal sum(List<RecordItem> records, RecordType type, LocalDate today) {
        LocalDate from = today.minusMonths(6);
        return records.stream()
                .filter(r -> r.type() == type && !r.date().isBefore(from))
                .map(RecordItem::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
