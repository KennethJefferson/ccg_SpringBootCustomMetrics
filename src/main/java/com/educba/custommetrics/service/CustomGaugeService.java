package com.educba.custommetrics.service;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Demonstrates custom Gauge metrics using Micrometer.
 *
 * Unlike Counters (which only increment), Gauges can go up and down.
 * Gauges are perfect for measuring current values like:
 * - Active connections
 * - Queue sizes
 * - Cache sizes
 * - Memory usage
 *
 * Metrics created:
 * - gauge.active.users: Number of currently active users
 * - gauge.queue.size: Current size of processing queue
 * - gauge.system.load: Simulated system load metric
 *
 * @author EduCBA
 */
@Service
@Slf4j
public class CustomGaugeService {

    private final MeterRegistry meterRegistry;

    // Atomic values for thread-safe gauge tracking
    private final AtomicInteger activeUsers = new AtomicInteger(0);
    private final AtomicInteger queueSize = new AtomicInteger(0);
    private final AtomicInteger systemLoad = new AtomicInteger(0);

    @Autowired
    public CustomGaugeService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    /**
     * Initialize gauges after construction.
     */
    @PostConstruct
    public void initializeGauges() {
        // Active users gauge
        Gauge.builder("gauge.active.users", activeUsers, AtomicInteger::get)
                .description("Number of currently active users")
                .tag("type", "users")
                .register(meterRegistry);

        // Queue size gauge
        Gauge.builder("gauge.queue.size", queueSize, AtomicInteger::get)
                .description("Current size of processing queue")
                .tag("type", "queue")
                .register(meterRegistry);

        // System load gauge
        Gauge.builder("gauge.system.load", systemLoad, AtomicInteger::get)
                .description("Current system load percentage")
                .tag("type", "load")
                .register(meterRegistry);

        // Initialize with demo values
        simulateActivity();

        log.info("Custom gauge metrics initialized successfully");
        log.info("Check gauges at: /actuator/metrics/gauge.active.users");
    }

    /**
     * Simulates user activity to demonstrate gauge behavior.
     */
    private void simulateActivity() {
        // Simulate some users logging in
        userLoggedIn();
        userLoggedIn();
        userLoggedIn();

        // Add items to queue
        addToQueue();
        addToQueue();
        addToQueue();
        addToQueue();

        // Set initial system load
        setSystemLoad(45);

        log.info("Initial simulation: {} active users, queue size: {}, system load: {}%",
                activeUsers.get(), queueSize.get(), systemLoad.get());
    }

    // ==========================================
    // Active Users Management
    // ==========================================

    public void userLoggedIn() {
        int current = activeUsers.incrementAndGet();
        log.debug("User logged in. Active users: {}", current);
    }

    public void userLoggedOut() {
        int current = activeUsers.decrementAndGet();
        log.debug("User logged out. Active users: {}", current);
    }

    public int getActiveUserCount() {
        return activeUsers.get();
    }

    // ==========================================
    // Queue Management
    // ==========================================

    public void addToQueue() {
        int current = queueSize.incrementAndGet();
        log.debug("Item added to queue. Queue size: {}", current);
    }

    public void removeFromQueue() {
        int current = queueSize.decrementAndGet();
        log.debug("Item removed from queue. Queue size: {}", current);
    }

    public int getQueueSize() {
        return queueSize.get();
    }

    // ==========================================
    // System Load Management
    // ==========================================

    public void setSystemLoad(int load) {
        systemLoad.set(Math.max(0, Math.min(100, load)));
        log.debug("System load set to: {}%", systemLoad.get());
    }

    public void incrementLoad(int amount) {
        int newLoad = Math.min(100, systemLoad.addAndGet(amount));
        systemLoad.set(newLoad);
        log.debug("System load increased to: {}%", newLoad);
    }

    public void decrementLoad(int amount) {
        int newLoad = Math.max(0, systemLoad.addAndGet(-amount));
        systemLoad.set(newLoad);
        log.debug("System load decreased to: {}%", newLoad);
    }

    public int getSystemLoad() {
        return systemLoad.get();
    }
}
