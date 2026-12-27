package com.nordhamn.scoring.score;

import com.nordhamn.scoring.event.FinancialDataUpdated;
import com.nordhamn.scoring.rule.ScoreCalculator;
import com.nordhamn.scoring.rule.ScoreCalculator.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ScoringService {

    private static final Logger log = LoggerFactory.getLogger(ScoringService.class);

    private final CreditScoreRepository scores;
    private final ScoreCalculator calculator;
    private final LatestScoreCache latestScoreCache;

    public ScoringService(CreditScoreRepository scores, ScoreCalculator calculator, LatestScoreCache latestScoreCache) {
        this.scores = scores;
        this.calculator = calculator;
        this.latestScoreCache = latestScoreCache;
    }

    /** Kafka can deliver one message two times. The second time we return the score we already have. */
    public CreditScore calculateOnce(FinancialDataUpdated event) {
        return scores.findByRequestId(event.requestId())
                .map(existing -> {
                    log.info("requestId={} already calculated, using the saved score",
                            event.requestId());
                    return existing;
                })
                .orElseGet(() -> calculateAndSave(event));
    }

    private CreditScore calculateAndSave(FinancialDataUpdated event) {
        Result result = calculator.calculate(event.records());

        // 1. save in MySQL. save() has its own transaction, so now it is committed
        CreditScore saved = scores.save(
                new CreditScore(event.requestId(), event.customerId(), result.score(),
                        result.reasons(), event.bureauDataAvailable()));

        // 2. only now remove the old score from Redis
        latestScoreCache.remove(event.customerId());
        return saved;
    }
}
