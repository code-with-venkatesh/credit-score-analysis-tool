package com.nordhamn.scoring;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.nordhamn.scoring.event.FinancialDataUpdated;
import com.nordhamn.scoring.score.CreditScoreRepository;
import com.nordhamn.scoring.score.LatestScoreCache;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.kafka.core.KafkaTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.mysql.MySQLContainer;

/** Real MySQL, Kafka and Redis in Docker. Run with: mvn verify */
@SpringBootTest
@Testcontainers
class ScoringFlowIT {

    @Container @ServiceConnection
    static MySQLContainer mysql = new MySQLContainer("mysql:8.4");

    @Container @ServiceConnection
    static KafkaContainer kafka = new KafkaContainer("apache/kafka:4.1.1");

    @Container @ServiceConnection(name = "redis")
    static GenericContainer<?> redis = new GenericContainer<>("redis:8-alpine").withExposedPorts(6379);

    @Autowired KafkaTemplate<String, String> kafkaTemplate;
    @Autowired CreditScoreRepository scores;
    @Autowired LatestScoreCache latestScoreCache;

    /** Challenge 1: Kafka gives us the same message two times. */
    @Test
    void sameMessageTwiceGivesOneScore() {
        UUID requestId = UUID.randomUUID();
        send(101, message(requestId, 101, ""));
        send(101, message(requestId, 101, ""));

        UUID next = UUID.randomUUID();                  // same customer, so it comes after both messages
        send(101, message(next, 101, ""));
        waitForScore(next);

        assertThat(scores.findTop20ByCustomerIdOrderByIdDesc(101L))
                .extracting(s -> s.getRequestId()).containsExactly(next, requestId);
    }

    /** Challenge 4: the officer must not see the old score from Redis. */
    @Test
    void newScoreReplacesTheOldOneInTheCache() {
        UUID first = UUID.randomUUID();
        send(102, message(first, 102, ""));
        waitForScore(first);
        int oldScore = latestScoreCache.get(102L).score();      // now it is in Redis

        UUID second = UUID.randomUUID();
        send(102, message(second, 102, """
                {"type": "MISSED_PAYMENT", "amount": 500, "date": "%s"}""".formatted(java.time.LocalDate.now().minusMonths(1))));
        waitForScore(second);

        await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                assertThat(latestScoreCache.get(102L).score()).isEqualTo(oldScore - 80 - 40));
    }

    /** Challenge 5: one broken message must not stop the good messages behind it. */
    @Test
    void brokenMessageGoesToTheDeadLetterTopic() {
        send(103, "this is not json");
        UUID good = UUID.randomUUID();
        send(103, message(good, 103, ""));

        waitForScore(good);
        assertThat(readDeadLetters()).containsExactly("this is not json");
    }

    private void send(long customerId, String message) {
        kafkaTemplate.send(FinancialDataUpdated.TOPIC, String.valueOf(customerId), message).join();
    }

    private String message(UUID requestId, long customerId, String records) {
        return """
                {"requestId": "%s", "customerId": %d, "requestedBy": "anna@nordhamn.example",
                 "bureauDataAvailable": true, "records": [%s]}""".formatted(requestId, customerId, records);
    }

    private void waitForScore(UUID requestId) {
        await().atMost(Duration.ofSeconds(30)).until(() -> scores.findByRequestId(requestId).isPresent());
    }

    private List<String> readDeadLetters() {
        try (var consumer = new KafkaConsumer<>(Map.<String, Object>of(
                "bootstrap.servers", kafka.getBootstrapServers(), "group.id", "test", "auto.offset.reset", "earliest"),
                new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(List.of(FinancialDataUpdated.TOPIC + "-dlt"));
            List<String> values = new java.util.ArrayList<>();
            await().atMost(Duration.ofSeconds(20)).until(() -> {
                consumer.poll(Duration.ofMillis(500)).forEach(r -> values.add(r.value()));
                return !values.isEmpty();
            });
            return values;
        }
    }
}
