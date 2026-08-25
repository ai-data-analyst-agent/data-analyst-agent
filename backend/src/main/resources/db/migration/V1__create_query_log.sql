CREATE TABLE query_log (
    id BIGSERIAL PRIMARY KEY,
    question TEXT NOT NULL,
    generated_sql TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
