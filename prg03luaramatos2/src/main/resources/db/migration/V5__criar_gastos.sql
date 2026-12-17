-- Alinha o nome da coluna ao padrão do Hibernate, apenas se ainda estiver no formato antigo
SET @antiga = (SELECT COUNT(*) FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'usuario' AND column_name = 'dataNascimento');
SET @nova = (SELECT COUNT(*) FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'usuario' AND column_name = 'data_nascimento');
SET @sql = IF(@antiga = 1 AND @nova = 0,
    'ALTER TABLE usuario RENAME COLUMN dataNascimento TO data_nascimento', 'SELECT 1');
PREPARE comando FROM @sql;
EXECUTE comando;
DEALLOCATE PREPARE comando;

CREATE TABLE categoria (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(255) NOT NULL,
    usuario_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_categoria_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id)
);

CREATE TABLE etiqueta (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(255) NOT NULL,
    usuario_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_etiqueta_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id)
);

CREATE TABLE forma_pagamento (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(255) NOT NULL,
    PRIMARY KEY (id)
);
INSERT INTO forma_pagamento (nome) VALUES ('Dinheiro'), ('Pix'), ('Débito'), ('Crédito');

CREATE TABLE gasto (
    id BIGINT NOT NULL AUTO_INCREMENT,
    descricao VARCHAR(255) NOT NULL,
    valor DECIMAL(12,2) NOT NULL,
    data_gasto DATE NOT NULL,
    usuario_id BIGINT NOT NULL,
    categoria_id BIGINT NOT NULL,
    conta_id BIGINT,
    forma_pagamento_id BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT fk_gasto_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id),
    CONSTRAINT fk_gasto_categoria FOREIGN KEY (categoria_id) REFERENCES categoria(id),
    CONSTRAINT fk_gasto_conta FOREIGN KEY (conta_id) REFERENCES Conta(id),
    CONSTRAINT fk_gasto_forma FOREIGN KEY (forma_pagamento_id) REFERENCES forma_pagamento(id)
);

CREATE TABLE gasto_etiqueta (
    gasto_id BIGINT NOT NULL,
    etiqueta_id BIGINT NOT NULL,
    PRIMARY KEY (gasto_id, etiqueta_id),
    CONSTRAINT fk_ge_gasto FOREIGN KEY (gasto_id) REFERENCES gasto(id),
    CONSTRAINT fk_ge_etiqueta FOREIGN KEY (etiqueta_id) REFERENCES etiqueta(id)
);

-- Administrador para demonstração
INSERT INTO usuario (nome, cpf, login, senha)
SELECT 'Gestora', '00000000000', 'gestora', 'gestora123' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE login = 'gestora');
INSERT INTO administradores (id)
SELECT u.id FROM usuario u WHERE u.login = 'gestora'
AND NOT EXISTS (SELECT 1 FROM administradores a WHERE a.id = u.id);
