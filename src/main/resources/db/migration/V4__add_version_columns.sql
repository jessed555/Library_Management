-- Used by JPA @Version (optimistic locking) to stop two requests changing the same row at once.
ALTER TABLE books ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE users ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
