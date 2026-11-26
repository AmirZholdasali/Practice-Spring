package com.example.firstpractice.client;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record OpenLibraryDoc(String title,
                             @JsonProperty("author_name") List<String> authorName,
                             @JsonProperty("first_publish_year") Integer firstPublishYear) {}
