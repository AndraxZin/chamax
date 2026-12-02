-- Chamax: quem abre (solicitante) e o que foi aberto (chamado)
DROP TABLE IF EXISTS chamado;
DROP TABLE IF EXISTS solicitante;

CREATE TABLE solicitante (
    id       SERIAL PRIMARY KEY,
    nome     VARCHAR(100) NOT NULL,
    gerencia VARCHAR(100) NOT NULL
);

CREATE TABLE chamado (
    id             SERIAL PRIMARY KEY,
    descricao      VARCHAR(200) NOT NULL,
    tipo           VARCHAR(20)  NOT NULL,   -- 'TIC' ou 'SISTEMAS'
    urgente        BOOLEAN      NOT NULL,
    tem_reserva    BOOLEAN      NOT NULL,   -- só vale no TIC
    prioridade     INT          NOT NULL,   -- 1 a 3 no Sistemas; 0 no TIC
    solicitante_id INT          NOT NULL REFERENCES solicitante(id)   -- chave estrangeira
);

INSERT INTO solicitante (nome, gerencia) VALUES ('Marina Rocha', 'Marketing');
INSERT INTO solicitante (nome, gerencia) VALUES ('Paulo Mendes', 'Financeiro');

INSERT INTO chamado (descricao, tipo, urgente, tem_reserva, prioridade, solicitante_id)
VALUES ('Projetor da sala 3 não liga, reunião em andamento', 'TIC', TRUE, FALSE, 0, 1);
INSERT INTO chamado (descricao, tipo, urgente, tem_reserva, prioridade, solicitante_id)
VALUES ('Corrigir data no documento de viagens', 'SISTEMAS', FALSE, FALSE, 2, 2);
