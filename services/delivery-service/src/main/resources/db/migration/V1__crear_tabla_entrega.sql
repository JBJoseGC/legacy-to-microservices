CREATE TABLE prueba_entrega (
    id             BIGSERIAL    PRIMARY KEY,
    numero_guia    VARCHAR(40)  NOT NULL UNIQUE,
    cliente        VARCHAR(150) NOT NULL,
    destino        VARCHAR(150) NOT NULL,
    estado         VARCHAR(20)  NOT NULL,
    receptor       VARCHAR(150),
    documento      VARCHAR(20),
    url_evidencia  VARCHAR(500),
    entregado_en   TIMESTAMP,
    creado_en      TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_entrega_estado ON prueba_entrega (estado);
