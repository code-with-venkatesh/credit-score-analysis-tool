package com.nordhamn.scoring.rule;

import java.time.LocalDate;
import java.util.List;

import com.nordhamn.scoring.event.FinancialDataUpdated.RecordItem;

/** One rule looks at one thing and gives plus or minus points. A new rule is a new class, no old class changes. */
public interface ScoreRule {

    record Points(int points, String reason) { }

    Points apply(List<RecordItem> records, LocalDate today);
}
