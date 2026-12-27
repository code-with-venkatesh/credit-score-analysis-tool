package com.nordhamn.scoring.score;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** One row for each credit check. Rows are never updated, so the table is also the score history. */
@Entity
@Table(name = "credit_scores")
public class CreditScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JdbcTypeCode(SqlTypes.CHAR)
    private UUID requestId;         // unique in the table

    private Long customerId;
    private int score;

    @Enumerated(EnumType.STRING)
    private RiskBand band;

    @JdbcTypeCode(SqlTypes.JSON)
    private List<String> reasons;

    private boolean bureauDataUsed;
    private Instant calculatedAt;

    protected CreditScore() {
    }

    public CreditScore(UUID requestId, Long customerId, int score, List<String> reasons, boolean bureauDataUsed) {
        this.requestId = requestId;
        this.customerId = customerId;
        this.score = score;
        this.band = RiskBand.of(score);
        this.reasons = reasons;
        this.bureauDataUsed = bureauDataUsed;
        this.calculatedAt = Instant.now();
    }

    public UUID getRequestId() { return requestId; }
    public Long getCustomerId() { return customerId; }
    public int getScore() { return score; }
    public RiskBand getBand() { return band; }
    public List<String> getReasons() { return reasons; }
    public boolean isBureauDataUsed() { return bureauDataUsed; }
    public Instant getCalculatedAt() { return calculatedAt; }
}
