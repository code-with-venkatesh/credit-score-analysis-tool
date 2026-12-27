package com.nordhamn.data.creditcheck;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.nordhamn.data.customer.FinancialRecord;

/** The event for credit-scoring-service. It has no name and no personal number, because scoring does not need them. */
public record FinancialDataUpdated(
        UUID requestId,
        Long customerId,
        String requestedBy,
        boolean bureauDataAvailable,
        List<RecordItem> records,
        Instant createdAt) {

    public static final String TOPIC = "financial-data-updated";

    public record RecordItem(FinancialRecord.Type type, BigDecimal amount, LocalDate date) { }
}
