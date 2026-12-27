package com.nordhamn.report.event;

import com.nordhamn.report.ReportService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class CreditScoreListener {

    private final ReportService reportService;

    public CreditScoreListener(ReportService reportService) {
        this.reportService = reportService;
    }

    @KafkaListener(topics = CreditScoreUpdated.TOPIC)
    public void onCreditScore(CreditScoreUpdated event) {
        reportService.createAndSend(event);
    }
}
