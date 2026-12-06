ALTER TABLE usuario
    ADD COLUMN tentativas_login_falhas INT NOT NULL DEFAULT 0,
    ADD COLUMN bloqueado_ate DATETIME NULL;

CREATE TABLE redefinicao_senha
(
    id         INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT         NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    expira_em  DATETIME    NOT NULL,
    usado_em   DATETIME NULL,
    criado_em  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_redefinicao_token UNIQUE (token_hash),
    CONSTRAINT fk_redefinicao_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuario (id) ON DELETE CASCADE
);

CREATE INDEX idx_redefinicao_usuario ON redefinicao_senha (usuario_id);