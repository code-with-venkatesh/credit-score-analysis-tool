package com.nordhamn.scoring.config;

import com.nordhamn.scoring.event.CreditScoreUpdated;
import com.nordhamn.scoring.event.FinancialDataUpdated;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.converter.StringJacksonJsonMessageConverter;
import org.springframework.kafka.support.converter.RecordMessageConverter;
import org.springframework.util.backoff.ExponentialBackOff;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class KafkaConfig {

    /** The message is plain JSON. The listener's parameter type decides which class it becomes. */
    @Bean
    RecordMessageConverter jsonConverter(JsonMapper jsonMapper) {
        return new StringJacksonJsonMessageConverter(jsonMapper);
    }

    /**
     * A failed message is tried again after 1, 2 and 4 seconds. Then it goes to the "-dlt" topic,
     * so one bad message does not stop all the messages behind it.
     * A message that is not valid JSON goes to the "-dlt" topic at once, because trying again cannot help.
     */
    @Bean
    DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<?, ?> template) {
        ExponentialBackOff backOff = new ExponentialBackOff(1000, 2);
        backOff.setMaxAttempts(3);
        return new DefaultErrorHandler(new DeadLetterPublishingRecoverer(template), backOff);
    }

    // The topic we read is made by data-collection-service. We name it here too, so it does not matter who starts first.
    @Bean
    NewTopic financialDataUpdated() {
        return TopicBuilder.name(FinancialDataUpdated.TOPIC).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic creditScoreUpdated() {
        return TopicBuilder.name(CreditScoreUpdated.TOPIC).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic financialDataDeadLetters() {
        return TopicBuilder.name(FinancialDataUpdated.TOPIC + "-dlt").partitions(3).replicas(1).build();
    }
}
