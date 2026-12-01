ALTER TABLE usuario_credencial
    ADD COLUMN versao_token INTEGER NOT NULL DEFAULT 0;

CREATE TABLE recuperacao_senha_limite (
    email_normalizado VARCHAR(255) PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    envios INTEGER NOT NULL DEFAULT 0,
    ultimo_envio_em TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_recuperacao_senha_limite_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT ck_recuperacao_senha_limite_envios
        CHECK (envios BETWEEN 0 AND 4)
);
