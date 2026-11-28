package com.example.firstpractice.events;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String BOOKS_CREATED = "books.created";

    @Bean
    public NewTopic booksCreatedTopic() {
        return TopicBuilder.name(BOOKS_CREATED)
                .partitions(3)
                .replicas(1)
                .build();
    }

    public static final String BOOKS_CREATED_DLT = BOOKS_CREATED + "-dlt";

    @Bean
    public NewTopic booksCreatedDltTopic() {
        return TopicBuilder.name(BOOKS_CREATED_DLT).partitions(3).replicas(1).build();
    }
}