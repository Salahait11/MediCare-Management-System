package com.hms.projectSpringBoot.security.ratelimit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * Selects memory (default / single-node) or Redis (multi-node) login rate-limit backend.
 */
@Configuration
public class RateLimitConfig {

    private static final Logger log = LoggerFactory.getLogger(RateLimitConfig.class);

    @Bean
    @ConditionalOnProperty(name = "security.rate-limit.backend", havingValue = "memory", matchIfMissing = true)
    public LoginRateLimiter inMemoryLoginRateLimiter(
            @Value("${security.rate-limit.login.max-attempts:5}") int maxAttempts,
            @Value("${security.rate-limit.login.window-ms:60000}") long windowMs) {
        log.info("Login rate-limit backend=memory (max={} / {}ms) — single-node only",
                maxAttempts, windowMs);
        return new InMemoryLoginRateLimiter(maxAttempts, windowMs);
    }

    @Configuration
    @ConditionalOnProperty(name = "security.rate-limit.backend", havingValue = "redis")
    static class RedisRateLimitConfiguration {

        @Bean
        public RedisConnectionFactory redisConnectionFactory(
                @Value("${spring.data.redis.host:redis}") String host,
                @Value("${spring.data.redis.port:6379}") int port,
                @Value("${spring.data.redis.password:}") String password,
                @Value("${spring.data.redis.database:0}") int database) {
            RedisStandaloneConfiguration conf = new RedisStandaloneConfiguration(host, port);
            conf.setDatabase(database);
            if (password != null && !password.isBlank()) {
                conf.setPassword(password);
            }
            log.info("Redis rate-limit connection → {}:{} db={}", host, port, database);
            return new LettuceConnectionFactory(conf);
        }

        @Bean
        public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory factory) {
            return new StringRedisTemplate(factory);
        }

        @Bean
        public LoginRateLimiter redisLoginRateLimiter(
                StringRedisTemplate stringRedisTemplate,
                @Value("${security.rate-limit.login.max-attempts:5}") int maxAttempts,
                @Value("${security.rate-limit.login.window-ms:60000}") long windowMs) {
            log.info("Login rate-limit backend=redis (max={} / {}ms) — multi-node safe",
                    maxAttempts, windowMs);
            return new RedisLoginRateLimiter(stringRedisTemplate, maxAttempts, windowMs);
        }
    }
}
