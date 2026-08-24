package com.jgc.transport.domain;

/**
 * El monolito manejaba los estados como strings sueltos ("REGISTRADA",
 * "ENTREGADA"), asi que un typo compilaba sin problema y explotaba en
 * produccion. Aqui el compilador no lo permite.
 */
public enum EstadoGuia {
    REGISTRADA,
    EN_RUTA,
    ENTREGADA,
    ANULADA;

    /** Transiciones validas. La regla vive en el dominio, no en el servicio. */
    public boolean puedeTransicionarA(EstadoGuia destino) {
        return switch (this) {
            case REGISTRADA -> destino == EN_RUTA || destino == ANULADA;
            case EN_RUTA    -> destino == ENTREGADA || destino == ANULADA;
            case ENTREGADA, ANULADA -> false;
        };
    }
}
