-- PostgreSQL crea una sola base al arrancar el contenedor.
-- Cada microservicio necesita la suya: base de datos por servicio es lo que
-- permite desplegarlos y escalarlos de forma independiente.
CREATE DATABASE transporte;
CREATE DATABASE entrega;
CREATE DATABASE logistica;  -- la del monolito, para comparar
