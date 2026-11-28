package com.example.firstpractice.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class BookEventsRelay {

    private static final Logger log = LoggerFactory.getLogger(BookEventsRelay.class);

    private final KafkaTemplate<String, BookCreated> kafka;

    public BookEventsRelay(KafkaTemplate<String, BookCreated> kafka) {
        this.kafka = kafka;
    }

    @TransactionalEventListener
    public void on(BookCreated event) {
        String key = String.valueOf(event.bookId());

        kafka.send(KafkaTopicConfig.BOOKS_CREATED, key, event)
                .whenComplete((result, error) -> {
                    if (error != null) {
                        log.error("Failed to send event {}", event.eventId(), error);
                    } else {
                        log.info("Sent event {} key={} partition={} offset={}",
                                event.eventId(), key,
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}