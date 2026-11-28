package com.example.firstpractice.events;

import java.time.Instant;
import java.util.UUID;

public record BookCreated(
        UUID eventId,
        long bookId,
        String title,
        int pages,
        Instant occurredAt,
        int version) {
}