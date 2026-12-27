package com.nordhamn.scoring.score;

import java.time.Instant;
import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

/**
 * The latest score of a customer. It is read from Redis, and from MySQL when Redis does not have it.
 * This is a separate bean, because @Cacheable works only when the call comes from another bean.
 */
@Component
public class LatestScoreCache {

    public static final String CACHE = "latest-score";

    public record LatestScore(Long customerId, int score, RiskBand band, List<String> reasons,
                              boolean bureauDataUsed, Instant calculatedAt) {
        static LatestScore from(CreditScore s) {
            return new LatestScore(s.getCustomerId(), s.getScore(), s.getBand(), List.copyOf(s.getReasons()),
                    s.isBureauDataUsed(), s.getCalculatedAt());
        }
    }

    private final CreditScoreRepository scores;

    public LatestScoreCache(CreditScoreRepository scores) {
        this.scores = scores;
    }

    @Cacheable(cacheNames = CACHE, key = "#customerId")
    public LatestScore get(Long customerId) {
        return scores.findFirstByCustomerIdOrderByIdDesc(customerId)
                .map(LatestScore::from)
                .orElseThrow(() -> new ScoreNotFoundException(customerId));
    }

    @CacheEvict(cacheNames = CACHE, key = "#customerId")
    public void remove(Long customerId) {
        // the annotation does the work
    }
}
