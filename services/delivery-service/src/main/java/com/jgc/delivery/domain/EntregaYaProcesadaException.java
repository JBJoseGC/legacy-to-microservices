package com.jgc.delivery.domain;

public class EntregaYaProcesadaException extends RuntimeException {

    public EntregaYaProcesadaException(String numeroGuia, EstadoEntrega estado) {
        super("La guia %s ya fue procesada (estado %s)".formatted(numeroGuia, estado));
    }
}
