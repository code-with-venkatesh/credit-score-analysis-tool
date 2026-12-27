package com.nordhamn.data.bureau;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("bureau")
public record BureauProperties(String url, Duration connectTimeout, Duration readTimeout) {
}
