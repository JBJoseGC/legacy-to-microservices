package com.jgc.transport.application;

/**
 * El monolith usaba un contador int mutable dentro de un singleton: dos
 * requests simultaneos generaban el mismo numero. Se aisla detras de un
 * puerto para poder inyectar un generador determinista en los tests.
 */
public interface GeneradorNumeroGuia {

    String siguiente();
}
