
package com.jango.aicodereviewer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AiCodeReviewerApplicationTests {

    @Value("${local.server.port}")
    private int port;

    @MockitoBean
    private CodeReviewService codeReviewService;

    @Test
    void contextLoads() {
    }

    @Test
    void healthCheckShouldReturnUp() throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/health"))
                .GET()
                .build();

        HttpResponse<String> response =
                HttpClient.newHttpClient().send(
                        request, HttpResponse.BodyHandlers.ofString()
                );

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("UP"));
    }

    @Test
    void emptyCodeShouldReturnBadRequest() throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/review"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        "{\"code\":\"\",\"language\":\"Java\"}"
                ))
                .build();

        HttpResponse<String> response =
                HttpClient.newHttpClient().send(
                        request, HttpResponse.BodyHandlers.ofString()
                );

        assertEquals(400, response.statusCode());
    }

    @Test
    void missingLanguageShouldReturnBadRequest() throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/review"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        "{\"code\":\"int a = 10;\",\"language\":\"\"}"
                ))
                .build();

        HttpResponse<String> response =
                HttpClient.newHttpClient().send(
                        request, HttpResponse.BodyHandlers.ofString()
                );

        assertEquals(400, response.statusCode());
    }

    @Test
    void aiFailureShouldReturnBadGateway() throws Exception {

        when(codeReviewService.reviewCode(
                "public void test() {}", "Java"
        )).thenThrow(new RuntimeException("Simulated AI failure"));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/review"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        "{\"code\":\"public void test() {}\",\"language\":\"Java\"}"
                ))
                .build();

        HttpResponse<String> response =
                HttpClient.newHttpClient().send(
                        request, HttpResponse.BodyHandlers.ofString()
                );

        assertEquals(502, response.statusCode());
        assertTrue(response.body().contains("AI_REVIEW_FAILED"));
    }
}
