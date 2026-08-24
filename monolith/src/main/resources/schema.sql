-- Esquema del monolito.
--
-- Observese lo que NO tiene, comparado con las migraciones Flyway de los
-- microservicios: ni indices, ni restricciones CHECK, ni claves foraneas,
-- ni control de versiones del esquema. Se creaba a mano en cada ambiente
-- y nadie sabia con certeza si desarrollo y produccion coincidian.

CREATE TABLE IF NOT EXISTS guia_remision (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero        VARCHAR(60),
    cliente       VARCHAR(200),
    destino       VARCHAR(200),
    kilometros    DOUBLE,
    tarifa        DOUBLE,
    estado        VARCHAR(30),
    observaciones VARCHAR(1000)
);

CREATE TABLE IF NOT EXISTS prueba_entrega (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero_guia VARCHAR(60),
    receptor    VARCHAR(200),
    dni         VARCHAR(30),
    fecha       TIMESTAMP
);
