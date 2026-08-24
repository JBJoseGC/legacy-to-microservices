CREATE TABLE guia_remision (
    id              BIGSERIAL      PRIMARY KEY,
    numero          VARCHAR(40)    NOT NULL UNIQUE,
    cliente         VARCHAR(150)   NOT NULL,
    destino         VARCHAR(150)   NOT NULL,
    kilometros      NUMERIC(10, 2) NOT NULL,
    tarifa          NUMERIC(12, 2) NOT NULL,
    estado          VARCHAR(20)    NOT NULL,
    observaciones   VARCHAR(500),
    creado_en       TIMESTAMP      NOT NULL DEFAULT NOW(),
    actualizado_en  TIMESTAMP
);

-- El monolito hacia SELECT * sin indices. Aqui se indexa lo que se consulta.
CREATE INDEX idx_guia_estado  ON guia_remision (estado);
CREATE INDEX idx_guia_cliente ON guia_remision (cliente);
