package com.nordhamn.data.config;

import com.nordhamn.data.creditcheck.FinancialDataUpdated;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopics {

    // 3 partitions: up to 3 scoring instances can work at the same time.
    // The key is the customer id, so all events of one customer stay in order.
    @Bean
    NewTopic financialDataUpdated() {
        return TopicBuilder.name(FinancialDataUpdated.TOPIC).partitions(3).replicas(1).build();
    }
}
