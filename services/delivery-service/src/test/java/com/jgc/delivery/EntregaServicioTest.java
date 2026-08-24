package com.jgc.delivery;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jgc.delivery.application.AlmacenEvidencias;
import com.jgc.delivery.application.ConfirmarEntregaComando;
import com.jgc.delivery.application.EntregaRepositorio;
import com.jgc.delivery.application.EntregaServicio;
import com.jgc.delivery.domain.EstadoEntrega;
import com.jgc.delivery.domain.PruebaEntrega;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EntregaServicioTest {

    @Mock
    private EntregaRepositorio repositorio;

    @Mock
    private AlmacenEvidencias almacen;

    private EntregaServicio servicio;

    @BeforeEach
    void setUp() {
        servicio = new EntregaServicio(repositorio, almacen);
    }

    @Test
    @DisplayName("Crea la entrega pendiente al recibir el evento de la guia")
    void creaDesdeGuia() {
        when(repositorio.existePorGuia("GR-1")).thenReturn(false);

        servicio.crearDesdeGuia("GR-1", "YOBEL SCM", "LIMA");

        verify(repositorio).guardar(any(PruebaEntrega.class));
    }

    @Test
    @DisplayName("Es idempotente: un evento repetido de Kafka no duplica el registro")
    void ignoraEventoDuplicado() {
        // Kafka garantiza entrega "al menos una vez": tras un rebalanceo el
        // mismo evento puede llegar dos veces. Sin esta guarda, tendriamos
        // dos entregas para la misma guia.
        when(repositorio.existePorGuia("GR-1")).thenReturn(true);

        servicio.crearDesdeGuia("GR-1", "YOBEL SCM", "LIMA");

        verify(repositorio, never()).guardar(any());
    }

    @Test
    @DisplayName("Al confirmar con evidencia, la guarda en el almacen y enlaza la URL")
    void confirmaConEvidencia() {
        PruebaEntrega entrega = PruebaEntrega.desdeGuia("GR-1", "YOBEL SCM", "LIMA");

        when(repositorio.buscarPorGuia("GR-1")).thenReturn(Optional.of(entrega));
        when(almacen.guardar(any(), any(), any())).thenReturn("file:///evidencias/GR-1/foto.jpg");
        when(repositorio.guardar(any(PruebaEntrega.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        var comando = new ConfirmarEntregaComando("GR-1", "Maria Quispe", "40567819",
                "contenido-falso".getBytes(StandardCharsets.UTF_8), "foto.jpg");

        PruebaEntrega resultado = servicio.confirmar(comando);

        assertThat(resultado.estado()).isEqualTo(EstadoEntrega.ENTREGADA);
        assertThat(resultado.urlEvidencia()).isEqualTo("file:///evidencias/GR-1/foto.jpg");
        verify(almacen).guardar("GR-1", "contenido-falso".getBytes(StandardCharsets.UTF_8), "foto.jpg");
    }

    @Test
    @DisplayName("Sin evidencia adjunta, no llama al almacen")
    void confirmaSinEvidencia() {
        PruebaEntrega entrega = PruebaEntrega.desdeGuia("GR-1", "YOBEL SCM", "LIMA");

        when(repositorio.buscarPorGuia("GR-1")).thenReturn(Optional.of(entrega));
        when(repositorio.guardar(any(PruebaEntrega.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        servicio.confirmar(new ConfirmarEntregaComando("GR-1", "Maria Quispe", "40567819", null, null));

        verify(almacen, never()).guardar(any(), any(), any());
    }
}
