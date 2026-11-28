CREATE TABLE processed_events (
                                  event_id   UUID PRIMARY KEY,
                                  handled_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE book_audit (
                            id       BIGSERIAL PRIMARY KEY,
                            event_id UUID         NOT NULL,
                            book_id  BIGINT       NOT NULL,
                            title    VARCHAR(255) NOT NULL
);