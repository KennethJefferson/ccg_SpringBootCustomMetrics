package com.educba.custommetrics.endpoint;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.util.Random;

/**
 * Custom Health Indicator that adds application-specific health checks.
 *
 * Custom health indicators appear in the /actuator/health endpoint
 * alongside built-in health checks (disk space, database, etc.).
 *
 * The health check name is derived from the class name:
 * CustomHealthIndicator -> "custom"
 *
 * This will appear in health response as:
 * {
 *   "status": "UP",
 *   "components": {
 *     "custom": {
 *       "status": "UP",
 *       "details": { ... }
 *     }
 *   }
 * }
 *
 * @author EduCBA
 */
@Component
public class CustomHealthIndicator implements HealthIndicator {

    private final Random random = new Random();

    @Override
    public Health health() {
        // Simulate a health check (e.g., checking external service connectivity)
        boolean isHealthy = performHealthCheck();

        if (isHealthy) {
            return Health.up()
                    .withDetail("customService", "Available")
                    .withDetail("externalAPI", "Connected")
                    .withDetail("databasePool", "Healthy")
                    .withDetail("cacheStatus", "Active")
                    .withDetail("lastChecked", System.currentTimeMillis())
                    .build();
        } else {
            return Health.down()
                    .withDetail("customService", "Degraded")
                    .withDetail("error", "Service temporarily unavailable")
                    .withDetail("lastChecked", System.currentTimeMillis())
                    .build();
        }
    }

    /**
     * Simulates a health check.
     * In real applications, this would check:
     * - Database connectivity
     * - External service availability
     * - File system access
     * - Memory/CPU thresholds
     */
    private boolean performHealthCheck() {
        // 95% chance of being healthy for demo purposes
        return random.nextInt(100) < 95;
    }
}
