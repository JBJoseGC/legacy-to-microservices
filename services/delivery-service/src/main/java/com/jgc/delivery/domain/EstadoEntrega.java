package com.jgc.delivery.domain;

public enum EstadoEntrega {
    PENDIENTE,
    ENTREGADA,
    RECHAZADA;

    public boolean puedeTransicionarA(EstadoEntrega destino) {
        return this == PENDIENTE && (destino == ENTREGADA || destino == RECHAZADA);
    }
}
