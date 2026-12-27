package com.nordhamn.report;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import java.util.UUID;

import com.nordhamn.report.event.CreditScoreUpdated;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.mysql.MySQLContainer;

@SpringBootTest
@Testcontainers
class ReportFlowIT {

    @Container @ServiceConnection
    static MySQLContainer mysql = new MySQLContainer("mysql:8.4");

    @Container @ServiceConnection
    static KafkaContainer kafka = new KafkaContainer("apache/kafka:4.1.1");

    @Autowired KafkaTemplate<String, String> kafkaTemplate;
    @Autowired CreditReportRepository reports;
    @MockitoBean JavaMailSender mailSender;

    /** Challenge 1: the officer must not get the same email two times. */
    @Test
    void sameEventTwiceSendsOneEmail() {
        String event = event(UUID.randomUUID(), 201);
        send(201, event);
        send(201, event);
        send(201, event(UUID.randomUUID(), 201));       // comes after both, because the key is the same

        verify(mailSender, timeout(30_000).times(2)).send(any(SimpleMailMessage.class));
        verifyNoMoreInteractions(mailSender);
        assertThat(reports.findAll()).filteredOn(r -> r.getCustomerId() == 201).hasSize(2);
    }

    @Test
    void emailIsSentLaterWhenTheMailServerWasDown() {
        doThrow(new MailSendException("mail server is down")).doNothing().when(mailSender).send(any(SimpleMailMessage.class));
        send(202, event(UUID.randomUUID(), 202));

        verify(mailSender, timeout(30_000).times(2)).send(any(SimpleMailMessage.class));
        assertThat(reports.findAll()).filteredOn(r -> r.getCustomerId() == 202).hasSize(1);
    }

    private void send(long customerId, String event) {
        kafkaTemplate.send(CreditScoreUpdated.TOPIC, String.valueOf(customerId), event).join();
    }

    private String event(UUID requestId, long customerId) {
        return """
                {"requestId": "%s", "customerId": %d, "requestedBy": "anna@nordhamn.example", "score": 700,
                 "band": "MEDIUM", "reasons": ["+50 test"], "bureauDataUsed": true}""".formatted(requestId, customerId);
    }
}
