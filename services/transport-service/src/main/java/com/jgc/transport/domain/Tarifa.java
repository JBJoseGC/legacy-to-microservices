package com.jgc.transport.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Objeto de valor con la politica de tarifas.
 *
 * En el monolito esto eran tres constantes privadas dentro de la clase de
 * acceso a datos: cambiar una tarifa exigia recompilar y desplegar todo.
 * Aqui los valores llegan por configuracion y la formula es testeable
 * de forma aislada, sin base de datos ni contexto de Spring.
 *
 * Tambien se cambio double por BigDecimal: con dinero, el redondeo binario
 * de double produce diferencias de centimos que en banca son inaceptables.
 */
public record Tarifa(BigDecimal base, BigDecimal porKilometro, BigDecimal recargoLima) {

    public Tarifa {
        if (base == null || porKilometro == null || recargoLima == null) {
            throw new IllegalArgumentException("La politica de tarifas no admite valores nulos");
        }
    }

    public BigDecimal calcular(BigDecimal kilometros, String destino) {
        if (kilometros == null || kilometros.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Los kilometros deben ser mayores a cero");
        }

        BigDecimal monto = base.add(porKilometro.multiply(kilometros));

        if (destino != null && destino.toUpperCase().contains("LIMA")) {
            monto = monto.multiply(recargoLima);
        }

        return monto.setScale(2, RoundingMode.HALF_UP);
    }
}
