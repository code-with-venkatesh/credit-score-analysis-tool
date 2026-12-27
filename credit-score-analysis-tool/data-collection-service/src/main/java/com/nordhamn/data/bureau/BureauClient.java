package com.nordhamn.data.bureau;

import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Calls the credit bureau, which is a third party system and can be slow or down.
 * The timeout stops one slow call. The circuit breaker stops calling when many calls fail.
 */
@Component
public class BureauClient {

    private static final Logger log = LoggerFactory.getLogger(BureauClient.class);

    public record BureauRecord(String type, BigDecimal amount, LocalDate date) { }

    public record BureauReport(List<BureauRecord> records) { }

    private final RestClient restClient;
    private final CircuitBreaker circuitBreaker;

    public BureauClient(RestClient.Builder builder, BureauProperties properties, CircuitBreakerFactory<?, ?> breakers) {
        HttpClient httpClient = HttpClient.newBuilder().connectTimeout(properties.connectTimeout()).build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(properties.readTimeout());
        this.restClient = builder.baseUrl(properties.url()).requestFactory(requestFactory).build();
        this.circuitBreaker = breakers.create("bureau");
    }

    /** Empty means "the bureau did not answer", so the caller can decide what to do. */
    public Optional<BureauReport> fetch(String personalNumber) {
        return circuitBreaker.run(
                () -> Optional.ofNullable(restClient.get()
                        .uri("/reports/{personalNumber}", personalNumber)
                        .retrieve()
                        .body(BureauReport.class)),
                error -> {
                    log.warn("Credit bureau did not answer: {}", error.getClass().getSimpleName());
                    return Optional.empty();
                });
    }
}
