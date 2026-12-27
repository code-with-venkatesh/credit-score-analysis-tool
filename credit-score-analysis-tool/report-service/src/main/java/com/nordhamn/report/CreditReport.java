package com.nordhamn.report;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.nordhamn.report.event.CreditScoreUpdated;
import com.nordhamn.report.event.CreditScoreUpdated.Band;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "credit_reports")
public class CreditReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JdbcTypeCode(SqlTypes.CHAR)
    private UUID requestId;

    private Long customerId;
    private int score;

    @Enumerated(EnumType.STRING)
    private Band band;

    private String suggestion;

    @JdbcTypeCode(SqlTypes.JSON)
    private List<String> reasons;

    private String requestedBy;
    private Instant createdAt;
    private Instant emailSentAt;

    protected CreditReport() {
    }

    public CreditReport(CreditScoreUpdated event, String suggestion) {
        this.requestId = event.requestId();
        this.customerId = event.customerId();
        this.score = event.score();
        this.band = event.band();
        this.reasons = event.reasons();
        this.requestedBy = event.requestedBy();
        this.suggestion = suggestion;
        this.createdAt = Instant.now();
    }

    public void markEmailSent() {
        this.emailSentAt = Instant.now();
    }

    public boolean isEmailSent() { return emailSentAt != null; }
    public Long getId() { return id; }
    public UUID getRequestId() { return requestId; }
    public Long getCustomerId() { return customerId; }
    public int getScore() { return score; }
    public Band getBand() { return band; }
    public String getSuggestion() { return suggestion; }
    public List<String> getReasons() { return reasons; }
    public String getRequestedBy() { return requestedBy; }
    public Instant getCreatedAt() { return createdAt; }
}
