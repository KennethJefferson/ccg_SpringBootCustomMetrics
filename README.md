# Spring Boot Custom Metrics Demo

A comprehensive Spring Boot application demonstrating custom Actuator metrics creation and custom endpoint implementation for application-specific monitoring needs.

## Overview

This project demonstrates advanced Spring Boot Actuator concepts:

1. **Custom Counter Metrics** - Track login success/failure attempts using Micrometer Counters
2. **Custom Gauge Metrics** - Monitor active users, queue sizes, and system load
3. **Custom Actuator Endpoints** - Create your own `/actuator/educba` endpoint
4. **Cache Metrics Integration** - Automatic cache hit/miss tracking
5. **Custom Health Indicators** - Extend the `/actuator/health` endpoint

## Features

### Custom Metrics

| Metric Name | Type | Description |
|-------------|------|-------------|
| `counter.login.success` | Counter | Number of successful login attempts |
| `counter.login.failure` | Counter | Number of failed login attempts |
| `counter.login.total` | Counter | Total login attempts |
| `gauge.active.users` | Gauge | Currently active users |
| `gauge.queue.size` | Gauge | Current processing queue size |
| `gauge.system.load` | Gauge | System load percentage |

### Custom Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/actuator/educba` | GET | Custom EduCBA endpoint info |
| `/actuator/educba/status` | GET | Application status details |
| `/actuator/educba/details` | GET | Endpoint configuration details |
| `/actuator/educba/metrics-summary` | GET | Available custom metrics list |
| `/actuator/allendpoints` | GET | List all available actuator endpoints |

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- IDE (IntelliJ IDEA, Eclipse, VS Code)

## Quick Start

### 1. Clone and Build

```bash
cd Project_SpringBootCustomMetrics
mvn clean install
```

### 2. Run the Application

```bash
mvn spring-boot:run
```

Or run from IDE by executing `CustomMetricsApplication.java`

### 3. Access Endpoints

Once running, the application is available at `http://localhost:8080`

**Key URLs:**
- Actuator Base: http://localhost:8080/actuator
- All Metrics: http://localhost:8080/actuator/metrics
- Custom Endpoint: http://localhost:8080/actuator/educba
- Health Check: http://localhost:8080/actuator/health

## API Reference

### REST Endpoints

#### Login Metrics

```bash
# Attempt login (simulates metric recording)
POST /api/metrics/login?username=educba&password=Password@123

# Get login statistics
GET /api/metrics/login/stats
```

#### Gauge Metrics

```bash
# User login (increments active users)
POST /api/metrics/users/login

# User logout (decrements active users)
POST /api/metrics/users/logout

# Get all gauge values
GET /api/metrics/gauges

# Add to queue
POST /api/metrics/queue/add

# Remove from queue
POST /api/metrics/queue/remove

# Set system load
POST /api/metrics/load?value=75
```

#### Cache Metrics

```bash
# Get user (demonstrates cache hit/miss)
GET /api/metrics/cache/user/1

# Get product
GET /api/metrics/cache/product/1

# Clear all caches
POST /api/metrics/cache/clear

# Simulate cache operations
POST /api/metrics/cache/simulate
```

#### Summary

```bash
# Get complete metrics summary
GET /api/metrics/summary
```

### Actuator Endpoints

```bash
# View specific metric
GET /actuator/metrics/counter.login.success

# View all metrics names
GET /actuator/metrics

# Custom endpoint
GET /actuator/educba

# All endpoints list
GET /actuator/allendpoints

# Health with details
GET /actuator/health

# Prometheus format (for Prometheus scraping)
GET /actuator/prometheus
```

## Project Structure

```
src/main/java/com/educba/custommetrics/
├── CustomMetricsApplication.java    # Main application class
├── config/
│   └── MetricsConfiguration.java    # Micrometer configuration
├── controller/
│   └── MetricsController.java       # REST API controller
├── endpoint/
│   ├── EduCbaCustomEndpoint.java    # Custom actuator endpoint
│   ├── AllEndpointsEndpoint.java    # Lists all endpoints
│   └── CustomHealthIndicator.java   # Custom health check
└── service/
    ├── EduCbaLoginService.java      # Login metrics service
    ├── CustomGaugeService.java      # Gauge metrics service
    └── CacheMetricService.java      # Cache demonstration service
```

## Key Concepts Demonstrated

### 1. Counter Service (Micrometer)

```java
// Create a counter
Counter counter = Counter.builder("counter.login.success")
    .description("Successful logins")
    .tag("service", "login")
    .register(meterRegistry);

// Increment
counter.increment();
```

### 2. Gauge Service (Micrometer)

```java
// Create a gauge tied to an AtomicInteger
Gauge.builder("gauge.active.users", activeUsers, AtomicInteger::get)
    .description("Active users count")
    .register(meterRegistry);
```

### 3. Custom Actuator Endpoint

```java
@Component
@Endpoint(id = "educba")
public class EduCbaCustomEndpoint {

    @ReadOperation
    public List<String> getEndpointInfo() {
        return List.of("Custom endpoint data");
    }
}
```

### 4. Custom Health Indicator

```java
@Component
public class CustomHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        return Health.up()
            .withDetail("service", "Available")
            .build();
    }
}
```

## Configuration

Key settings in `application.properties`:

```properties
# Expose all actuator endpoints
management.endpoints.web.exposure.include=*

# Health endpoint details
management.endpoint.health.show-details=always

# Actuator base path
management.endpoints.web.base-path=/actuator

# Enable caching for cache metrics
spring.cache.type=caffeine
```

## Testing

Run tests with:

```bash
mvn test
```

Tests verify:
- Application context loads
- Actuator endpoints accessible
- Custom metrics recorded correctly
- Gauge values update properly

## Integration with Monitoring Tools

### Prometheus

The application exposes a `/actuator/prometheus` endpoint for Prometheus scraping.

Add to `prometheus.yml`:

```yaml
scrape_configs:
  - job_name: 'spring-boot-app'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['localhost:8080']
```

### Grafana

Import Prometheus data and create dashboards for:
- Login attempt trends
- Active user monitoring
- Cache performance
- System load visualization

## Based On

This project is based on the EduCBA Spring Boot Actuator Tutorial series:
- Lecture 73: Cache Metrics in Spring Boot Actuator
- Lecture 74: Creating Own Metrics in Spring Boot
- Lecture 75-76: Creating Custom Endpoints in Spring Boot

## License

This project is for educational purposes, based on the EduCBA course materials.
