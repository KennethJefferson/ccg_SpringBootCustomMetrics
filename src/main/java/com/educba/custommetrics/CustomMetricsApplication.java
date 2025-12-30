package com.educba.custommetrics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Main application class for Spring Boot Custom Metrics Demo.
 *
 * This application demonstrates:
 * 1. Custom metrics using Counter and Gauge services (via Micrometer)
 * 2. Custom Actuator endpoints
 * 3. Cache metrics integration
 * 4. Tomcat session metrics
 *
 * Access the actuator endpoints at: http://localhost:8080/actuator
 *
 * @author EduCBA
 * @version 1.0.0
 */
@SpringBootApplication
@EnableCaching
public class CustomMetricsApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomMetricsApplication.class, args);

        System.out.println("\n========================================");
        System.out.println("  Custom Metrics Demo Application Started!");
        System.out.println("========================================");
        System.out.println("  Access endpoints at:");
        System.out.println("  - Actuator: http://localhost:8080/actuator");
        System.out.println("  - Metrics:  http://localhost:8080/actuator/metrics");
        System.out.println("  - Custom:   http://localhost:8080/actuator/educba");
        System.out.println("  - All Endpoints: http://localhost:8080/actuator/allendpoints");
        System.out.println("========================================\n");
    }
}
