package com.nordhamn.report.event;

import java.util.List;
import java.util.UUID;

public record CreditScoreUpdated(
        UUID requestId,
        Long customerId,
        String requestedBy,
        int score,
        Band band,
        List<String> reasons,
        boolean bureauDataUsed) {

    public static final String TOPIC = "credit-score-updated";

    public enum Band { LOW, MEDIUM, HIGH }
}
