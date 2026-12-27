package com.nordhamn.scoring.event;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * The event we read from Kafka. This is our own copy of the class with only the fields we need,
 * so data-collection-service can add a new field and we do not have to change.
 */
public record FinancialDataUpdated(
        UUID requestId,
        Long customerId,
        String requestedBy,
        boolean bureauDataAvailable,
        List<RecordItem> records) {

    public static final String TOPIC = "financial-data-updated";

    public enum RecordType { SALARY, LOAN_EMI, MISSED_PAYMENT }

    public record RecordItem(RecordType type, BigDecimal amount, LocalDate date) { }
}
