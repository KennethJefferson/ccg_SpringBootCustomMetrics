# CLAUDE.md - Spring Boot Custom Metrics Demo

## Project Overview

This is a Spring Boot 3.x application demonstrating custom Actuator metrics and endpoints. Based on EduCBA's Spring Boot Advanced course (Lectures 73-76).

## Key Files

### Source Code
- `CustomMetricsApplication.java` - Main entry point, enables caching
- `service/EduCbaLoginService.java` - Counter metrics for login tracking
- `service/CustomGaugeService.java` - Gauge metrics for dynamic values
- `service/CacheMetricService.java` - Cache operations with automatic metrics
- `endpoint/EduCbaCustomEndpoint.java` - Custom `/actuator/educba` endpoint
- `endpoint/AllEndpointsEndpoint.java` - Lists all endpoints
- `endpoint/CustomHealthIndicator.java` - Custom health check
- `controller/MetricsController.java` - REST API for metric manipulation
- `config/MetricsConfiguration.java` - Micrometer configuration

### Configuration
- `application.properties` - All actuator and cache settings

## Build Commands

```bash
# Build
mvn clean install

# Run
mvn spring-boot:run

# Test
mvn test

# Package
mvn package
```

## Key Endpoints

| Endpoint | Purpose |
|----------|---------|
| `/actuator` | All actuator endpoints |
| `/actuator/metrics` | All metrics list |
| `/actuator/metrics/{name}` | Specific metric |
| `/actuator/educba` | Custom endpoint |
| `/actuator/allendpoints` | List all endpoints |
| `/actuator/health` | Health with custom indicator |
| `/actuator/prometheus` | Prometheus format |
| `/api/metrics/*` | REST API for testing |

## Metric Names

### Counters
- `counter.login.success`
- `counter.login.failure`
- `counter.login.total`

### Gauges
- `gauge.active.users`
- `gauge.queue.size`
- `gauge.system.load`

## Architecture Notes

1. **Micrometer MeterRegistry** - Injected into services for metric creation
2. **Counter.builder()** - For incrementing metrics
3. **Gauge.builder()** - For dynamic value metrics
4. **@Endpoint annotation** - For custom actuator endpoints
5. **@ReadOperation/@WriteOperation** - Define endpoint methods
6. **HealthIndicator interface** - For custom health checks

## Spring Boot 3.x Changes

This project uses the modern Spring Boot 3.x Actuator API:
- `@Endpoint` instead of implementing `Endpoint<T>` interface
- `@ReadOperation` instead of `invoke()` method
- `WebEndpointsSupplier` for endpoint discovery

## Common Tasks

### Add New Counter Metric
```java
Counter.builder("custom.metric.name")
    .description("Description")
    .tag("key", "value")
    .register(meterRegistry);
```

### Add New Gauge Metric
```java
Gauge.builder("custom.gauge.name", valueSupplier, Supplier::get)
    .description("Description")
    .register(meterRegistry);
```

### Add New Custom Endpoint
```java
@Component
@Endpoint(id = "myendpoint")
public class MyEndpoint {
    @ReadOperation
    public Object invoke() { ... }
}
```

## Testing

Access after startup:
1. http://localhost:8080/actuator - See all endpoints
2. http://localhost:8080/actuator/metrics - All metrics
3. http://localhost:8080/api/metrics/summary - Application summary
