package com.hms.projectSpringBoot;

import com.hms.projectSpringBoot.security.CorsProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Redis Spring Boot autoconfig is excluded so the app starts without Redis when
 * {@code security.rate-limit.backend=memory} (default). Redis beans are created
 * only by {@link com.hms.projectSpringBoot.security.ratelimit.RateLimitConfig}
 * when backend=redis.
 */
@SpringBootApplication(exclude = {
        RedisAutoConfiguration.class,
        RedisRepositoriesAutoConfiguration.class
})
@EnableConfigurationProperties(CorsProperties.class)
@EnableScheduling
public class ProjectSpringBootApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProjectSpringBootApplication.class, args);
    }
}
