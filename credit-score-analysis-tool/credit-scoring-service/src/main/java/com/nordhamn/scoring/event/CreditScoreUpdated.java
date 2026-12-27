package com.nordhamn.scoring.event;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.nordhamn.scoring.score.CreditScore;
import com.nordhamn.scoring.score.RiskBand;

public record CreditScoreUpdated(
        UUID requestId,
        Long customerId,
        String requestedBy,
        int score,
        RiskBand band,
        List<String> reasons,
        boolean bureauDataUsed,
        Instant calculatedAt) {

    public static final String TOPIC = "credit-score-updated";

    public static CreditScoreUpdated from(CreditScore s, String requestedBy) {
        return new CreditScoreUpdated(s.getRequestId(), s.getCustomerId(), requestedBy, s.getScore(), s.getBand(),
                s.getReasons(), s.isBureauDataUsed(), s.getCalculatedAt());
    }
}
