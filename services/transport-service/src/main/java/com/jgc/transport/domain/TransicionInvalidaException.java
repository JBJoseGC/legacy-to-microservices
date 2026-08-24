package com.jgc.transport.domain;

/** Excepcion de dominio: el monolito devolvia un Map con la clave "error". */
public class TransicionInvalidaException extends RuntimeException {

    private final String numeroGuia;

    public TransicionInvalidaException(String numeroGuia, EstadoGuia desde, EstadoGuia hacia) {
        super("La guia %s no puede pasar de %s a %s".formatted(numeroGuia, desde, hacia));
        this.numeroGuia = numeroGuia;
    }

    public String numeroGuia() {
        return numeroGuia;
    }
}
