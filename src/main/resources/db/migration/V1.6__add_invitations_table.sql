
CREATE TABLE IF NOT EXISTS invitations (
    id          BIGSERIAL PRIMARY KEY,
    client_id   BIGINT       NOT NULL,
    email       VARCHAR(100) NOT NULL,
    token       VARCHAR(64)  NOT NULL UNIQUE,
    created_at  DATE         NOT NULL,
    expires_at  DATE         NOT NULL,
    used_at     DATE,

    CONSTRAINT fk_invitations_client
        FOREIGN KEY (client_id) REFERENCES clients (id) ON DELETE CASCADE
);

COMMENT ON TABLE invitations IS 'Приглашения для регистрации клиентов';
COMMENT ON COLUMN invitations.client_id IS 'Ссылка на клиента (clients.id)';
COMMENT ON COLUMN invitations.email IS 'Email, на который отправлено приглашение';
COMMENT ON COLUMN invitations.token IS 'Уникальный токен приглашения';
COMMENT ON COLUMN invitations.created_at IS 'Дата создания приглашения';
COMMENT ON COLUMN invitations.expires_at IS 'Дата истечения срока действия';
COMMENT ON COLUMN invitations.used_at IS 'Дата использования (NULL = не использовано)';
