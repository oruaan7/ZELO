CREATE TABLE auditoria_atividades (
 id BIGSERIAL PRIMARY KEY, usuario VARCHAR(80) NOT NULL, operacao VARCHAR(20) NOT NULL,
 modulo VARCHAR(80) NOT NULL, descricao VARCHAR(500) NOT NULL, metodo_http VARCHAR(10) NOT NULL,
 caminho VARCHAR(500) NOT NULL, status_http INTEGER NOT NULL, criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_auditoria_criado_em ON auditoria_atividades(criado_em DESC);
CREATE INDEX idx_auditoria_usuario ON auditoria_atividades(usuario);
