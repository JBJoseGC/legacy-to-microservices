package com.jgc.transport;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.jgc.transport.domain.EstadoGuia;
import com.jgc.transport.domain.GuiaRemision;
import com.jgc.transport.domain.Tarifa;
import com.jgc.transport.domain.TransicionInvalidaException;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class GuiaRemisionTest {

    private final Tarifa tarifa = new Tarifa(
            new BigDecimal("12.50"), new BigDecimal("0.85"), new BigDecimal("1.15"));

    private GuiaRemision nuevaGuia() {
        return GuiaRemision.registrar("GR-20260101-ABC12345", "YOBEL SCM",
                "LIMA", new BigDecimal("40"), tarifa, "sin observaciones");
    }

    @Nested
    @DisplayName("Al registrar")
    class AlRegistrar {

        @Test
        @DisplayName("Nace en estado REGISTRADA con la tarifa ya calculada")
        void naceRegistrada() {
            GuiaRemision guia = nuevaGuia();

            assertThat(guia.estado()).isEqualTo(EstadoGuia.REGISTRADA);
            assertThat(guia.tarifa()).isPositive();
            assertThat(guia.creadoEn()).isNotNull();
        }

        @Test
        @DisplayName("No admite cliente vacio")
        void rechazaClienteVacio() {
            assertThatThrownBy(() -> GuiaRemision.registrar("GR-1", "  ", "LIMA",
                    new BigDecimal("10"), tarifa, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("cliente");
        }

        @Test
        @DisplayName("No admite destino vacio")
        void rechazaDestinoVacio() {
            assertThatThrownBy(() -> GuiaRemision.registrar("GR-1", "YOBEL", "",
                    new BigDecimal("10"), tarifa, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("destino");
        }
    }

    @Nested
    @DisplayName("Maquina de estados")
    class MaquinaEstados {

        @Test
        @DisplayName("REGISTRADA -> EN_RUTA -> ENTREGADA es el camino feliz")
        void caminoFeliz() {
            GuiaRemision guia = nuevaGuia();

            guia.cambiarEstado(EstadoGuia.EN_RUTA);
            assertThat(guia.estado()).isEqualTo(EstadoGuia.EN_RUTA);

            guia.cambiarEstado(EstadoGuia.ENTREGADA);
            assertThat(guia.estado()).isEqualTo(EstadoGuia.ENTREGADA);
            assertThat(guia.actualizadoEn()).isNotNull();
        }

        @Test
        @DisplayName("No se puede entregar una guia que nunca salio a ruta")
        void noPuedeSaltarseEnRuta() {
            GuiaRemision guia = nuevaGuia();

            assertThatThrownBy(() -> guia.cambiarEstado(EstadoGuia.ENTREGADA))
                    .isInstanceOf(TransicionInvalidaException.class);
        }

        @Test
        @DisplayName("Una guia entregada es terminal: no admite mas cambios")
        void entregadaEsTerminal() {
            GuiaRemision guia = nuevaGuia();
            guia.cambiarEstado(EstadoGuia.EN_RUTA);
            guia.cambiarEstado(EstadoGuia.ENTREGADA);

            assertThatThrownBy(() -> guia.cambiarEstado(EstadoGuia.ANULADA))
                    .isInstanceOf(TransicionInvalidaException.class);
        }

        @Test
        @DisplayName("Se puede anular mientras no este entregada")
        void puedeAnularse() {
            GuiaRemision guia = nuevaGuia();
            guia.cambiarEstado(EstadoGuia.ANULADA);

            assertThat(guia.estado()).isEqualTo(EstadoGuia.ANULADA);
        }
    }
}
