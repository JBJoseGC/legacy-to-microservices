package com.jgc.transport.infrastructure.persistence;

import com.jgc.transport.domain.GuiaRemision;

/** Traduce entre el dominio y la entidad JPA. */
final class GuiaMapper {

    private GuiaMapper() {
    }

    static GuiaEntity aEntity(GuiaRemision guia) {
        return new GuiaEntity(
                guia.id(), guia.numero(), guia.cliente(), guia.destino(),
                guia.kilometros(), guia.tarifa(), guia.estado(),
                guia.observaciones(), guia.creadoEn(), guia.actualizadoEn());
    }

    static GuiaRemision aDominio(GuiaEntity entity) {
        return GuiaRemision.rehidratar(
                entity.getId(), entity.getNumero(), entity.getCliente(), entity.getDestino(),
                entity.getKilometros(), entity.getTarifa(), entity.getEstado(),
                entity.getObservaciones(), entity.getCreadoEn(), entity.getActualizadoEn());
    }
}
