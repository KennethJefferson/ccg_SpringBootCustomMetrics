package com.educba.custommetrics.config;

import io.micrometer.core.aop.TimedAspect;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for custom metrics setup.
 *
 * This class configures:
 * 1. TimedAspect for @Timed annotation support
 * 2. Common tags for all metrics
 * 3. Additional metric customizations
 *
 * @author EduCBA
 */
@Configuration
public class MetricsConfiguration {

    /**
     * Enables the @Timed annotation for method-level timing metrics.
     *
     * Usage:
     * @Timed(value = "myMethod.timer", description = "Time taken to execute myMethod")
     * public void myMethod() { ... }
     *
     * Metrics will appear as: myMethod.timer with histogram data
     */
    @Bean
    public TimedAspect timedAspect(MeterRegistry registry) {
        return new TimedAspect(registry);
    }

    /**
     * Demonstrates how to create a custom timer programmatically.
     * Timers track both count and duration of events.
     */
    @Bean
    public Timer requestTimer(MeterRegistry registry) {
        return Timer.builder("api.request.duration")
                .description("Time taken to process API requests")
                .tag("endpoint", "all")
                .publishPercentiles(0.5, 0.9, 0.99)
                .publishPercentileHistogram()
                .register(registry);
    }
}
