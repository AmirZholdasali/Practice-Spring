package com.example.firstpractice.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class BookCreatedListener {

    private static final Logger log = LoggerFactory.getLogger(BookCreatedListener.class);

    private final ProcessedEvents processed;
    private final JdbcTemplate jdbc;

    public BookCreatedListener(ProcessedEvents processed, JdbcTemplate jdbc) {
        this.processed = processed;
        this.jdbc = jdbc;
    }

    @KafkaListener(topics = KafkaTopicConfig.BOOKS_CREATED, groupId = "book-audit")
    @Transactional
    public void on(BookCreated event) {
        if (!processed.markIfNew(event.eventId())) {
            log.info("Duplicate skipped: {}", event.eventId());
            return;
        }

        jdbc.update("INSERT INTO book_audit (event_id, book_id, title) VALUES (?, ?, ?)",
                event.eventId(), event.bookId(), event.title());
        log.info("Handled event {} for book {}", event.eventId(), event.bookId());
    }
}