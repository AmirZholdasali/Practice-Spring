package com.example.firstpractice.events;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ProcessedEvents {

    private final JdbcTemplate jdbc;

    public ProcessedEvents(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean markIfNew(UUID eventId) {
        int rows = jdbc.update(
                "INSERT INTO processed_events (event_id, handled_at) VALUES (?, now()) "
                        + "ON CONFLICT DO NOTHING",
                eventId);
        return rows == 1;
    }
}