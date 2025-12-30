package com.educba.custommetrics.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Custom service demonstrating how to create custom metrics using Micrometer.
 *
 * This service tracks login attempts (successful and failed) as custom metrics
 * that can be viewed via the /actuator/metrics endpoint.
 *
 * Key concepts demonstrated:
 * 1. Injecting MeterRegistry for metric creation
 * 2. Using Counter for incrementing metrics
 * 3. Recording successful and failed login attempts
 *
 * Metrics created:
 * - counter.login.success: Number of successful login attempts
 * - counter.login.failure: Number of failed login attempts
 * - counter.login.total: Total login attempts
 *
 * @author EduCBA
 */
@Service
@Slf4j
public class EduCbaLoginService {

    private final MeterRegistry meterRegistry;

    // Counters for tracking login metrics
    private Counter loginSuccessCounter;
    private Counter loginFailureCounter;
    private Counter loginTotalCounter;

    // Demo credentials (in production, use proper authentication)
    private static final String VALID_USERNAME = "educba";
    private static final String VALID_PASSWORD = "Password@123";

    @Autowired
    public EduCbaLoginService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        initializeCounters();
    }

    /**
     * Initialize the custom counters with tags for better metric organization.
     */
    private void initializeCounters() {
        // Success counter with descriptive tags
        this.loginSuccessCounter = Counter.builder("counter.login.success")
                .description("Number of successful login attempts")
                .tag("service", "login")
                .tag("outcome", "success")
                .register(meterRegistry);

        // Failure counter with descriptive tags
        this.loginFailureCounter = Counter.builder("counter.login.failure")
                .description("Number of failed login attempts")
                .tag("service", "login")
                .tag("outcome", "failure")
                .register(meterRegistry);

        // Total attempts counter
        this.loginTotalCounter = Counter.builder("counter.login.total")
                .description("Total number of login attempts")
                .tag("service", "login")
                .register(meterRegistry);

        log.info("Custom login metrics initialized successfully");
    }

    /**
     * Checks login credentials and records the attempt as a metric.
     *
     * @param username The username to check
     * @param password The password to check
     * @return true if login successful, false otherwise
     */
    public boolean loginStatus(String username, String password) {
        // Increment total attempts counter
        loginTotalCounter.increment();

        boolean result;

        // Validate credentials (case-sensitive check as per tutorial)
        if (VALID_USERNAME.equals(username) && VALID_PASSWORD.equals(password)) {
            // Successful login - increment success counter
            loginSuccessCounter.increment();
            result = true;
            log.info("Login successful for user: {}", username);
        } else {
            // Failed login - increment failure counter
            loginFailureCounter.increment();
            result = false;
            log.warn("Login failed for user: {}", username);
        }

        return result;
    }

    /**
     * Simulates multiple login attempts to demonstrate the metrics.
     * Called after bean initialization.
     */
    @PostConstruct
    public void loginCheck() {
        log.info("Starting login check simulation...");

        // Simulate 5 successful login attempts
        for (int i = 0; i < 5; i++) {
            loginStatus("educba", "Password@123");
        }

        // Simulate failed login attempts (wrong username)
        loginStatus("wronguser", "Password@123");

        // Simulate failed login attempt (wrong password)
        loginStatus("educba", "wrongpassword");

        log.info("Login check simulation completed.");
        log.info("Check metrics at: /actuator/metrics/counter.login.success");
        log.info("Check metrics at: /actuator/metrics/counter.login.failure");
        log.info("Check metrics at: /actuator/metrics/counter.login.total");
    }

    /**
     * Get the current count of successful logins.
     */
    public double getSuccessCount() {
        return loginSuccessCounter.count();
    }

    /**
     * Get the current count of failed logins.
     */
    public double getFailureCount() {
        return loginFailureCounter.count();
    }

    /**
     * Get the total login attempts.
     */
    public double getTotalCount() {
        return loginTotalCounter.count();
    }
}
