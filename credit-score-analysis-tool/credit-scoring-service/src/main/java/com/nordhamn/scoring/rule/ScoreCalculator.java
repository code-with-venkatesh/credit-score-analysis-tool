package com.nordhamn.scoring.rule;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.nordhamn.scoring.event.FinancialDataUpdated.RecordItem;
import com.nordhamn.scoring.rule.ScoreRule.Points;
import org.springframework.stereotype.Component;

@Component
public class ScoreCalculator {

    static final int START = 600;
    static final int LOWEST = 300;
    static final int HIGHEST = 850;

    public record Result(int score, List<String> reasons) { }

    private final List<ScoreRule> rules;      // Spring gives us all the beans that implement ScoreRule
    private final Clock clock;

    public ScoreCalculator(List<ScoreRule> rules, Clock clock) {
        this.rules = rules;
        this.clock = clock;
    }

    public Result calculate(List<RecordItem> records) {
        LocalDate today = LocalDate.now(clock);
        int score = START;
        List<String> reasons = new ArrayList<>();
        for (ScoreRule rule : rules) {
            Points result = rule.apply(records, today);
            score += result.points();
            reasons.add("%+d %s".formatted(result.points(), result.reason()));
        }
        return new Result(Math.clamp(score, LOWEST, HIGHEST), reasons);
    }
}
