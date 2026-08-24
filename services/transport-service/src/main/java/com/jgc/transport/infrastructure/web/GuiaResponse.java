package com.jgc.transport.infrastructure.web;

import com.jgc.transport.domain.EstadoGuia;
import com.jgc.transport.domain.GuiaRemision;
import java.math.BigDecimal;
import java.time.Instant;

public record GuiaResponse(
        String numero,
        String cliente,
        String destino,
        BigDecimal kilometros,
        BigDecimal tarifa,
        EstadoGuia estado,
        String observaciones,
        Instant creadoEn) {

    public static GuiaResponse de(GuiaRemision guia) {
        return new GuiaResponse(
                guia.numero(), guia.cliente(), guia.destino(), guia.kilometros(),
                guia.tarifa(), guia.estado(), guia.observaciones(), guia.creadoEn());
    }
}
