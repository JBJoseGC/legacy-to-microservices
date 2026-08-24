package com.jgc.delivery.infrastructure.web;

import com.jgc.delivery.domain.EstadoEntrega;
import com.jgc.delivery.domain.PruebaEntrega;
import java.time.Instant;

public record EntregaResponse(
        String numeroGuia,
        String cliente,
        String destino,
        EstadoEntrega estado,
        String receptor,
        String documento,
        String urlEvidencia,
        Instant entregadoEn) {

    public static EntregaResponse de(PruebaEntrega entrega) {
        return new EntregaResponse(
                entrega.numeroGuia(), entrega.cliente(), entrega.destino(), entrega.estado(),
                entrega.receptor(), entrega.documento(), entrega.urlEvidencia(),
                entrega.entregadoEn());
    }
}
