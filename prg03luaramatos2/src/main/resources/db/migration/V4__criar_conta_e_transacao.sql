CREATE TABLE IF NOT EXISTS Conta (
    id BIGINT NOT NULL AUTO_INCREMENT,
    titular_id BIGINT,
    nome VARCHAR(255),
    saldo DOUBLE NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_conta_titular FOREIGN KEY (titular_id) REFERENCES usuario(id)
);

CREATE TABLE IF NOT EXISTS Transacao (
    id BIGINT NOT NULL AUTO_INCREMENT,
    valor DOUBLE NOT NULL,
    data VARCHAR(255),
    tipo ENUM('RECEITA','DESPESA'),
    conta_id BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT fk_transacao_conta FOREIGN KEY (conta_id) REFERENCES Conta(id)
);
