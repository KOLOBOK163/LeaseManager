CREATE TABLE IF NOT EXISTS client_verifications (
    id BIGSERIAL PRIMARY KEY,
    client_id BIGINT NOT NULL REFERENCES clients(id) ON DELETE CASCADE,
    source VARCHAR(30) NOT NULL,
    inn VARCHAR(20),
    result VARCHAR(20) NOT NULL,
    payload JSONB,
    verified_at TIMESTAMP NOT NULL DEFAULT now(),
    verified_by VARCHAR(100)
);

CREATE INDEX IF NOT EXISTS idx_verif_client ON client_verifications(client_id);