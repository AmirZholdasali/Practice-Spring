package com.example.firstpractice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record BookInfoResponse(String title, @JsonProperty("author_name") List<String> authorName,
                               @JsonProperty("first_publish_year") Integer firstPublishYear) {
}
