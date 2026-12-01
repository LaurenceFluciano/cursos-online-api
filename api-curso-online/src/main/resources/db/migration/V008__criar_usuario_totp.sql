CREATE TABLE usuario_totp (
    usuario_id BIGINT PRIMARY KEY,

    segredo_criptografado VARCHAR(255) NOT NULL,

    ultimo_passo BIGINT,

    configurado_em TIMESTAMP WITH TIME ZONE NOT NULL,

    ativado_em TIMESTAMP WITH TIME ZONE,

    CONSTRAINT fk_usuario_totp_credencial
        FOREIGN KEY (usuario_id)
        REFERENCES usuario_credencial(usuario_id)
        ON DELETE CASCADE
);