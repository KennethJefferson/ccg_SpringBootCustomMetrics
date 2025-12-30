package com.educba.custommetrics;

import com.educba.custommetrics.service.CustomGaugeService;
import com.educba.custommetrics.service.EduCbaLoginService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Custom Metrics application.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CustomMetricsApplicationTests {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private EduCbaLoginService loginService;

    @Autowired
    private CustomGaugeService gaugeService;

    @Test
    void contextLoads() {
        // Verify Spring context loads successfully
    }

    @Test
    void actuatorHealthEndpointIsAccessible() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/actuator/health",
                String.class
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void metricsEndpointIsAccessible() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/actuator/metrics",
                String.class
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void customEndpointIsAccessible() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/actuator/educba",
                String.class
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("EduCBA");
    }

    @Test
    void loginMetricsAreRecorded() {
        double initialSuccess = loginService.getSuccessCount();
        double initialFailure = loginService.getFailureCount();

        // Successful login
        loginService.loginStatus("educba", "Password@123");
        assertThat(loginService.getSuccessCount()).isEqualTo(initialSuccess + 1);

        // Failed login
        loginService.loginStatus("wrong", "wrong");
        assertThat(loginService.getFailureCount()).isEqualTo(initialFailure + 1);
    }

    @Test
    void gaugeMetricsWorkCorrectly() {
        int initialUsers = gaugeService.getActiveUserCount();

        gaugeService.userLoggedIn();
        assertThat(gaugeService.getActiveUserCount()).isEqualTo(initialUsers + 1);

        gaugeService.userLoggedOut();
        assertThat(gaugeService.getActiveUserCount()).isEqualTo(initialUsers);
    }

    @Test
    void allEndpointsEndpointIsAccessible() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/actuator/allendpoints",
                String.class
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("endpoints");
    }

    @Test
    void customMetricsAppearInMetricsEndpoint() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/actuator/metrics",
                String.class
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("counter.login");
    }
}
