package com.example.firstpractice.client;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.openlibrary")
public record OpenLibraryProperties(String baseUrl,
                                    Duration connectTimeout,
                                    Duration readTimeout) {}
