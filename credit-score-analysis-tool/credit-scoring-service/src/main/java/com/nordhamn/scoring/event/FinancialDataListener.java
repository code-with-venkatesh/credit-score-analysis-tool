package com.nordhamn.scoring.event;

import java.util.concurrent.TimeUnit;

import com.nordhamn.scoring.score.CreditScore;
import com.nordhamn.scoring.score.ScoringService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class FinancialDataListener {

    private static final Logger log = LoggerFactory.getLogger(FinancialDataListener.class);

    private final ScoringService scoringService;
    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper jsonMapper;

    public FinancialDataListener(ScoringService scoringService, KafkaTemplate<String, String> kafka, JsonMapper jsonMapper) {
        this.scoringService = scoringService;
        this.kafka = kafka;
        this.jsonMapper = jsonMapper;
    }

    /**
     * If any step fails, an exception goes out of this method. Kafka gives the same message again,
     * and that is safe, because the score of one requestId is saved only once.
     */
    @KafkaListener(topics = FinancialDataUpdated.TOPIC)
    public void onFinancialData(FinancialDataUpdated event) throws Exception {
        CreditScore score = scoringService.calculateOnce(event);

        String message = jsonMapper.writeValueAsString(CreditScoreUpdated.from(score, event.requestedBy()));
        kafka.send(CreditScoreUpdated.TOPIC, event.customerId().toString(), message).get(5, TimeUnit.SECONDS);

        log.info("requestId={} score {} sent for customer {}", event.requestId(), score.getScore(), event.customerId());
    }
}
