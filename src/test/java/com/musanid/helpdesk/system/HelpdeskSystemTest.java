package com.musanid.helpdesk.system;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Automated system (functional) test: starts the real server on a random port and runs the main
 * workflow over HTTP, exactly as a client would:
 * employee opens a ticket -> technician takes it and resolves it -> employee closes it.
 *
 * Owner: Osama Al-Harbi (testing).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class HelpdeskSystemTest {

    @Autowired
    private TestRestTemplate rest;

    private static HttpEntity<String> json(String body) {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(body, h);
    }

    @Test
    @SuppressWarnings("unchecked")
    void fullTicketLifeCycle() {
        TestRestTemplate employee = rest.withBasicAuth("employee@musanid.local", "Employee123");
        TestRestTemplate tech = rest.withBasicAuth("tech@musanid.local", "Tech12345");

        // 1. employee opens a ticket
        ResponseEntity<Map> created = employee.postForEntity("/api/tickets",
                json("{\"title\":\"Cannot log in\",\"description\":\"I forgot my password and my account is locked\",\"affectedUsers\":1}"),
                Map.class);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getBody().get("category")).isEqualTo("ACCOUNT");
        Number id = (Number) created.getBody().get("id");

        // 2. technician starts work
        ResponseEntity<Map> started = tech.exchange("/api/tickets/" + id + "/status", HttpMethod.PATCH,
                json("{\"status\":\"IN_PROGRESS\"}"), Map.class);
        assertThat(started.getBody().get("status")).isEqualTo("IN_PROGRESS");

        // 3. technician resolves with a note
        ResponseEntity<Map> resolved = tech.exchange("/api/tickets/" + id + "/status", HttpMethod.PATCH,
                json("{\"status\":\"RESOLVED\",\"note\":\"Password reset and account unlocked\"}"), Map.class);
        assertThat(resolved.getBody().get("status")).isEqualTo("RESOLVED");

        // 4. employee confirms and closes
        ResponseEntity<Map> closed = employee.exchange("/api/tickets/" + id + "/status", HttpMethod.PATCH,
                json("{\"status\":\"CLOSED\"}"), Map.class);
        assertThat(closed.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(closed.getBody().get("status")).isEqualTo("CLOSED");

        // 5. error case: a closed ticket cannot be reopened
        ResponseEntity<Map> reopen = tech.exchange("/api/tickets/" + id + "/status", HttpMethod.PATCH,
                json("{\"status\":\"IN_PROGRESS\"}"), Map.class);
        assertThat(reopen.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }
}
