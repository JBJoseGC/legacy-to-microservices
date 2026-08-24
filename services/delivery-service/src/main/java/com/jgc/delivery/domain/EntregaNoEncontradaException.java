package com.jgc.delivery.domain;

public class EntregaNoEncontradaException extends RuntimeException {

    public EntregaNoEncontradaException(String numeroGuia) {
        super("No existe una entrega pendiente para la guia " + numeroGuia);
    }
}
