package com.nordhamn.scoring.rule;

import java.time.LocalDate;
import java.util.List;

import com.nordhamn.scoring.event.FinancialDataUpdated.RecordItem;
import com.nordhamn.scoring.event.FinancialDataUpdated.RecordType;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class MissedPaymentRule implements ScoreRule {

    @Override
    public Points apply(List<RecordItem> records, LocalDate today) {
        LocalDate twoYearsAgo = today.minusYears(2);
        long missed = records.stream()
                .filter(r -> r.type() == RecordType.MISSED_PAYMENT)
                .filter(r -> r.date().isAfter(twoYearsAgo))
                .count();
        if (missed == 0) {
            return new Points(80, "No missed payment in the last 2 years");
        }
        int minus = (int) Math.min(missed * 40, 160);
        return new Points(-minus, "Missed payments in the last 2 years: " + missed);
    }
}
