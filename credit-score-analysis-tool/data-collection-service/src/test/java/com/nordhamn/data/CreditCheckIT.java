package com.nordhamn.data;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.Executors;

import com.nordhamn.data.creditcheck.CreditCheckService;
import com.nordhamn.data.outbox.OutboxRepository;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.mysql.MySQLContainer;

@SpringBootTest
@Testcontainers
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CreditCheckIT {

    @Container @ServiceConnection
    static MySQLContainer mysql = new MySQLContainer("mysql:8.4");

    @Container @ServiceConnection
    static KafkaContainer kafka = new KafkaContainer("apache/kafka:4.1.1");

    static volatile long bureauDelayMillis = 0;

    /** A small fake credit bureau that we can make slow. */
    @DynamicPropertySource
    static void fakeBureau(DynamicPropertyRegistry registry) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.createContext("/reports", exchange -> {
            try {
                Thread.sleep(bureauDelayMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            byte[] body = "{\"records\": []}".getBytes();
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        registry.add("bureau.url", () -> "http://localhost:" + server.getAddress().getPort());
    }

    @Autowired CreditCheckService creditCheckService;
    @Autowired OutboxRepository outbox;

    /** Challenge 2: Kafka is down, but the credit check must not be lost. */
    @Test
    @Order(1)
    void eventWaitsInTheOutboxWhileKafkaIsDown() {
        var docker = DockerClientFactory.instance().client();
        docker.pauseContainerCmd(kafka.getContainerId()).exec();
        try {
            creditCheckService.start(1L, "anna@nordhamn.example");
            assertThat(outbox.findAll()).hasSize(1).allMatch(e -> e.getSentAt() == null);
        } finally {
            docker.unpauseContainerCmd(kafka.getContainerId()).exec();
        }
        await().atMost(Duration.ofSeconds(40)).until(() -> outbox.findAll().getFirst().getSentAt() != null);
    }

    /** Challenge 3: the credit bureau is slow. */
    @Test
    @Order(2)
    void slowBureauDoesNotBlockTheOfficer() {
        bureauDelayMillis = 10_000;
        try {
            Instant start = Instant.now();
            var response = creditCheckService.start(1L, "anna@nordhamn.example");
            assertThat(Duration.between(start, Instant.now())).isLessThan(Duration.ofSeconds(4));   // timeout is 2 seconds
            assertThat(response.bureauDataAvailable()).isFalse();

            for (int i = 0; i < 5; i++) {
                creditCheckService.start(1L, "anna@nordhamn.example");
            }
            start = Instant.now();
            creditCheckService.start(1L, "anna@nordhamn.example");                                  // circuit is open now
            assertThat(Duration.between(start, Instant.now())).isLessThan(Duration.ofSeconds(1));
        } finally {
            bureauDelayMillis = 0;
        }
    }
}
