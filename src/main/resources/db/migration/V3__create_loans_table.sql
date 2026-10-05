CREATE TABLE loans(
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_user
            FOREIGN KEY (user_id) REFERENCES users(id),
    book_id BIGINT NOT NULL,
    CONSTRAINT fk_book
            FOREIGN KEY (book_id) REFERENCES books(id),
    borrowed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    returned_at TIMESTAMP,
    returned BOOLEAN NOT NULL DEFAULT FALSE


)