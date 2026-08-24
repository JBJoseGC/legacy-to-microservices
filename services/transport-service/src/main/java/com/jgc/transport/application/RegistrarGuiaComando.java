package com.jgc.transport.application;

import java.math.BigDecimal;

public record RegistrarGuiaComando(
        String cliente,
        String destino,
        BigDecimal kilometros,
        String observaciones) {
}
