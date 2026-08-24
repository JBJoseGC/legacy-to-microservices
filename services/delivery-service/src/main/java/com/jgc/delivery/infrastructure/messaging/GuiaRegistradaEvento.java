package com.jgc.delivery.infrastructure.messaging;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Copia local del contrato publicado por transport-service.
 *
 * Deliberadamente NO se comparte una libreria comun entre los dos servicios.
 * Un JAR compartido vuelve a acoplar los despliegues, que es justo lo que la
 * migracion queria evitar. Cada servicio declara lo que necesita leer y
 * tolera campos que no conoce.
 */
public record GuiaRegistradaEvento(
        String numero,
        String cliente,
        String destino,
        BigDecimal tarifa,
        Instant ocurridoEn) {
}
