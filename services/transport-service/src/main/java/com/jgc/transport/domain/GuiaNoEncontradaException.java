package com.jgc.transport.domain;

public class GuiaNoEncontradaException extends RuntimeException {

    public GuiaNoEncontradaException(String numero) {
        super("No existe la guia " + numero);
    }
}
