package com.nordhamn.scoring.rule;

import java.time.LocalDate;
import java.util.List;

import com.nordhamn.scoring.event.FinancialDataUpdated.RecordItem;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(4)
public class CreditHistoryRule implements ScoreRule {

    @Override
    public Points apply(List<RecordItem> records, LocalDate today) {
        LocalDate twoYearsAgo = today.minusYears(2);
        boolean longHistory = records.stream().anyMatch(r -> r.date().isBefore(twoYearsAgo));
        return longHistory
                ? new Points(50, "More than 2 years of history")
                : new Points(0, "Less than 2 years of history");
    }
}
