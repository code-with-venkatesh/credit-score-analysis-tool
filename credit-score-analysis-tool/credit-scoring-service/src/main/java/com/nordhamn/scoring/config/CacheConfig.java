package com.nordhamn.scoring.config;

import java.time.Clock;
import java.time.Duration;

import com.nordhamn.scoring.score.LatestScoreCache.LatestScore;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.LoggingCacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;
import tools.jackson.databind.json.JsonMapper;

@Configuration
@EnableCaching
public class CacheConfig implements CachingConfigurer {

    @Bean
    RedisCacheConfiguration cacheConfiguration(JsonMapper jsonMapper) {
        var json = new JacksonJsonRedisSerializer<>(jsonMapper, LatestScore.class);
        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(10))
                .disableCachingNullValues()
                .serializeValuesWith(SerializationPair.fromSerializer(json));
    }

    /** When Redis is down we write a log and read from MySQL. The officer still gets the score, only slower. */
    @Override
    public CacheErrorHandler errorHandler() {
        return new LoggingCacheErrorHandler();
    }

    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }
}
