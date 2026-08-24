package com.jgc.delivery;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.jgc.delivery.domain.EntregaYaProcesadaException;
import com.jgc.delivery.domain.EstadoEntrega;
import com.jgc.delivery.domain.PruebaEntrega;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PruebaEntregaTest {

    private PruebaEntrega nueva() {
        return PruebaEntrega.desdeGuia("GR-20260101-ABC12345", "YOBEL SCM", "LIMA");
    }

    @Test
    @DisplayName("Nace PENDIENTE al crearse desde el evento de la guia")
    void nacePendiente() {
        assertThat(nueva().estado()).isEqualTo(EstadoEntrega.PENDIENTE);
    }

    @Test
    @DisplayName("Confirmar registra receptor, documento y fecha")
    void confirmaEntrega() {
        PruebaEntrega entrega = nueva();
        entrega.confirmarEntrega("Maria Quispe", "40567819", "file:///evidencia.jpg");

        assertThat(entrega.estado()).isEqualTo(EstadoEntrega.ENTREGADA);
        assertThat(entrega.receptor()).isEqualTo("Maria Quispe");
        assertThat(entrega.documento()).isEqualTo("40567819");
        assertThat(entrega.entregadoEn()).isNotNull();
    }

    @Test
    @DisplayName("No se puede entregar dos veces la misma guia")
    void noPermiteDobleEntrega() {
        PruebaEntrega entrega = nueva();
        entrega.confirmarEntrega("Maria Quispe", "40567819", null);

        assertThatThrownBy(() -> entrega.confirmarEntrega("Otro", "123", null))
                .isInstanceOf(EntregaYaProcesadaException.class);
    }

    @Test
    @DisplayName("El receptor es obligatorio al confirmar")
    void receptorObligatorio() {
        assertThatThrownBy(() -> nueva().confirmarEntrega("  ", "123", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("receptor");
    }

    @Test
    @DisplayName("Una entrega rechazada no puede confirmarse despues")
    void rechazadaEsTerminal() {
        PruebaEntrega entrega = nueva();
        entrega.rechazar("Cliente ausente");

        assertThat(entrega.estado()).isEqualTo(EstadoEntrega.RECHAZADA);
        assertThatThrownBy(() -> entrega.confirmarEntrega("Maria", "123", null))
                .isInstanceOf(EntregaYaProcesadaException.class);
    }
}
