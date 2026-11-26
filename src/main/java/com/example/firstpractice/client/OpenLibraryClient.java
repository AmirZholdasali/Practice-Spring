package com.example.firstpractice.client;

import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Component
public class OpenLibraryClient {
    private final RestClient restClient;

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

    public Optional<OpenLibraryDoc> findByTitle(String title) {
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
