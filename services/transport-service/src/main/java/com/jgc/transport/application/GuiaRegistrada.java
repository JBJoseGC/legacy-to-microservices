package com.jgc.transport.application;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Evento de dominio publicado en Kafka.
 *
 * Es el contrato entre transport-service y delivery-service. Al ser un
 * record inmutable y serializable a JSON, cualquier otro servicio puede
 * suscribirse sin que transporte tenga que enterarse.
 */
public record GuiaRegistrada(
        String numero,
        String cliente,
        String destino,
        BigDecimal tarifa,
        Instant ocurridoEn) {

    public static GuiaRegistrada de(String numero, String cliente,
                                    String destino, BigDecimal tarifa) {
        return new GuiaRegistrada(numero, cliente, destino, tarifa, Instant.now());
    }
}
