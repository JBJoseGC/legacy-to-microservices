package com.jgc.transport;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.jgc.transport.domain.Tarifa;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Estas pruebas no levantan Spring ni tocan la base de datos: corren en
 * milisegundos. Esa es la ventaja concreta de tener el dominio aislado.
 * En el monolito, la formula de tarifa estaba enterrada dentro de un metodo
 * que abria conexiones JDBC, asi que era imposible testearla sola.
 */
class TarifaTest {

    private final Tarifa tarifa = new Tarifa(
            new BigDecimal("12.50"),
            new BigDecimal("0.85"),
            new BigDecimal("1.15"));

    @Test
    @DisplayName("Calcula base mas kilometros para un destino de provincia")
    void calculaTarifaProvincia() {
        BigDecimal resultado = tarifa.calcular(new BigDecimal("100"), "AREQUIPA");

        // 12.50 + (100 * 0.85) = 97.50
        assertThat(resultado).isEqualByComparingTo("97.50");
    }

    @Test
    @DisplayName("Aplica el recargo de 15% cuando el destino es Lima")
    void aplicaRecargoLima() {
        BigDecimal resultado = tarifa.calcular(new BigDecimal("100"), "LIMA - SJL");

        // (12.50 + 85.00) * 1.15 = 112.125 -> 112.13 con HALF_UP
        assertThat(resultado).isEqualByComparingTo("112.13");
    }

    @ParameterizedTest
    @CsvSource({"lima", "LIMA", "Lima Norte", "callao-LIMA"})
    @DisplayName("El recargo de Lima no depende de mayusculas ni del formato")
    void recargoInsensibleAMayusculas(String destino) {
        BigDecimal conLima = tarifa.calcular(new BigDecimal("50"), destino);
        BigDecimal sinLima = tarifa.calcular(new BigDecimal("50"), "TRUJILLO");

        assertThat(conLima).isGreaterThan(sinLima);
    }

    @Test
    @DisplayName("Rechaza kilometros en cero o negativos")
    void rechazaKilometrosInvalidos() {
        assertThatThrownBy(() -> tarifa.calcular(BigDecimal.ZERO, "LIMA"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("mayores a cero");

        assertThatThrownBy(() -> tarifa.calcular(new BigDecimal("-5"), "LIMA"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Usa BigDecimal para evitar el error de redondeo de double")
    void precisionDecimal() {
        // Con double, 0.1 + 0.2 da 0.30000000000000004. Con dinero eso
        // termina en descuadres contables.
        Tarifa centimos = new Tarifa(
                new BigDecimal("0.10"), new BigDecimal("0.20"), BigDecimal.ONE);

        assertThat(centimos.calcular(BigDecimal.ONE, "TRUJILLO"))
                .isEqualByComparingTo("0.30");
    }
}
