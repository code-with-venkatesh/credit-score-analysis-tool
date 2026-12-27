package com.nordhamn.scoring.rule;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import com.nordhamn.scoring.event.FinancialDataUpdated.RecordItem;
import com.nordhamn.scoring.event.FinancialDataUpdated.RecordType;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(3)
public class SteadySalaryRule implements ScoreRule {

    @Override
    public Points apply(List<RecordItem> records, LocalDate today) {
        LocalDate from = today.minusMonths(6);
        long months = records.stream()
                .filter(r -> r.type() == RecordType.SALARY && !r.date().isBefore(from))
                .map(r -> YearMonth.from(r.date()))
                .distinct()
                .count();
        return new Points(months >= 5 ? 50 : -30, "Salary came in " + months + " of the last 6 months");
    }
}
