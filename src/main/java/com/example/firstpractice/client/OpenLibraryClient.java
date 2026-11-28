package com.example.firstpractice.client;

import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

@Component
public class OpenLibraryClient {
    private final RestClient restClient;

    private static final Logger log = LoggerFactory.getLogger(OpenLibraryClient.class);

    public OpenLibraryClient(RestClient.Builder builder, OpenLibraryProperties properties) {
        HttpClientSettings settings = HttpClientSettings.defaults()
                .withTimeouts(properties.connectTimeout(), properties.readTimeout());

        ClientHttpRequestFactory requestFactory = ClientHttpRequestFactoryBuilder.detect()
                .build(settings);

        this.restClient = builder
                .baseUrl(properties.baseUrl())
                .requestFactory(requestFactory)
                .build();
    }

    @Retry(name = "openlibrary")
    @CircuitBreaker(name = "openlibrary")
    public Optional<OpenLibraryDoc> findByTitle(String title) {
        log.info("Calling Open Library: {}", title);
        OpenLibrarySearchResponse response = restClient.get()
                .uri("/search.json?title={title}&limit=1&fields=title,author_name,first_publish_year", title)
                .retrieve()
                .body(OpenLibrarySearchResponse.class);
        if (response == null || response.docs() == null || response.docs().isEmpty()) {
            return Optional.empty();
        } else {
            return Optional.of(response.docs().get(0));
        }
    }

}
