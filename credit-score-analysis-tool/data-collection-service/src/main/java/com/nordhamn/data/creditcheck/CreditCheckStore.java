package com.nordhamn.data.creditcheck;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.nordhamn.data.bureau.BureauClient.BureauReport;
import com.nordhamn.data.creditcheck.FinancialDataUpdated.RecordItem;
import com.nordhamn.data.customer.FinancialRecord;
import com.nordhamn.data.customer.FinancialRecord.Source;
import com.nordhamn.data.customer.FinancialRecord.Type;
import com.nordhamn.data.customer.FinancialRecordRepository;
import com.nordhamn.data.outbox.OutboxEvent;
import com.nordhamn.data.outbox.OutboxRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Component
public class CreditCheckStore {

    private final FinancialRecordRepository records;
    private final OutboxRepository outbox;
    private final JsonMapper jsonMapper;

    public CreditCheckStore(FinancialRecordRepository records, OutboxRepository outbox, JsonMapper jsonMapper) {
        this.records = records;
        this.outbox = outbox;
        this.jsonMapper = jsonMapper;
    }

    /** The new records and the event are saved in one transaction, so both are there or none. */
    @Transactional
    public void save(UUID requestId, Long customerId, String officerEmail,
                     Optional<BureauReport> bureauReport) {

        bureauReport.ifPresent(report -> replaceBureauRecords(customerId, report));

        List<RecordItem> items = records.findByCustomerId(customerId).stream()
                .map(r -> new RecordItem(r.getType(), r.getAmount(), r.getRecordDate()))
                .toList();

        var event = new FinancialDataUpdated(requestId, customerId, officerEmail,
                bureauReport.isPresent(), items, Instant.now());
        String json = jsonMapper.writeValueAsString(event);
        outbox.save(new OutboxEvent(FinancialDataUpdated.TOPIC, customerId.toString(), json));
    }

    private void replaceBureauRecords(Long customerId, BureauReport report) {
        records.deleteByCustomerAndSource(customerId, Source.BUREAU);
        records.saveAll(report.records().stream()
                .map(r -> new FinancialRecord(customerId, Type.valueOf(r.type()), Source.BUREAU, r.amount(), r.date()))
                .toList());
    }
}
