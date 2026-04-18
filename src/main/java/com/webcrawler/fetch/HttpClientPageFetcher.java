package com.webcrawler.fetch;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;

public class HttpClientPageFetcher implements PageFetcher {

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);
    private static final int MAX_RETRIES = 3;

    private final HttpClient client;

    public HttpClientPageFetcher() {
        this.client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(CONNECT_TIMEOUT)
                .build();
    }

    @Override
    public Optional<String> fetch(String url) {
        HttpRequest request = buildRequest(url);
        if (request == null) {
            return Optional.empty();
        }

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                HttpResponse<String> response =
                        client.send(request, HttpResponse.BodyHandlers.ofString());
                return toBody(response);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return Optional.empty();
            } catch (IOException e) {
                System.err.println("[" + System.currentTimeMillis() + "] ["
                        + Thread.currentThread().getName() + "] Attempt " + attempt
                        + "/" + MAX_RETRIES + " failed for " + url + ": " + e.getMessage());
                if (attempt == MAX_RETRIES) {
                    return Optional.empty();
                }

                sleepBeforeRetry(attempt);
            }
        }

        return Optional.empty();
    }

    private HttpRequest buildRequest(String url) {
        try {
            return HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(REQUEST_TIMEOUT)
                    .GET()
                    .build();
        } catch (IllegalArgumentException e) {
            System.err.println("Malformed URL: " + url);
            return null;
        }
    }

    private Optional<String> toBody(HttpResponse<String> response) {
        if (response.statusCode() >= 400) {
            return Optional.empty();
        }

        String contentType = response.headers()
                .firstValue("content-type")
                .orElse("");

        if (!contentType.contains("text/html")) {
            return Optional.empty();
        }

        return Optional.of(response.body());
    }

    private void sleepBeforeRetry(int attempt) {
        try {
            Thread.sleep(500L * attempt);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
