package com.jgc.transport;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jgc.transport.application.EventoPublicador;
import com.jgc.transport.application.GeneradorNumeroGuia;
import com.jgc.transport.application.GuiaRegistrada;
import com.jgc.transport.application.GuiaRepositorio;
import com.jgc.transport.application.GuiaServicio;
import com.jgc.transport.application.RegistrarGuiaComando;
import com.jgc.transport.domain.EstadoGuia;
import com.jgc.transport.domain.GuiaNoEncontradaException;
import com.jgc.transport.domain.GuiaRemision;
import com.jgc.transport.domain.Tarifa;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Prueba del caso de uso con dobles.
 *
 * Como GuiaServicio depende de interfaces y no de JPA ni de Kafka, se puede
 * verificar la orquestacion sin levantar PostgreSQL ni un broker. En el
 * monolito esto era imposible: la logica estaba pegada al DataSource.
 */
@ExtendWith(MockitoExtension.class)
class GuiaServicioTest {

    @Mock
    private GuiaRepositorio repositorio;

    @Mock
    private EventoPublicador publicador;

    @Mock
    private GeneradorNumeroGuia generadorNumero;

    private GuiaServicio servicio;

    private final Tarifa tarifa = new Tarifa(
            new BigDecimal("12.50"), new BigDecimal("0.85"), new BigDecimal("1.15"));

    @BeforeEach
    void setUp() {
        servicio = new GuiaServicio(repositorio, publicador, generadorNumero, tarifa);
    }

    @Test
    @DisplayName("Al registrar, guarda la guia y publica el evento GuiaRegistrada")
    void registraYPublicaEvento() {
        when(generadorNumero.siguiente()).thenReturn("GR-20260101-TEST0001");
        when(repositorio.guardar(any(GuiaRemision.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        var comando = new RegistrarGuiaComando(
                "YOBEL SCM", "LIMA - SJL", new BigDecimal("100"), "fragil");

        GuiaRemision resultado = servicio.registrar(comando);

        assertThat(resultado.numero()).isEqualTo("GR-20260101-TEST0001");
        assertThat(resultado.estado()).isEqualTo(EstadoGuia.REGISTRADA);
        assertThat(resultado.tarifa()).isEqualByComparingTo("112.13");

        ArgumentCaptor<GuiaRegistrada> captor = ArgumentCaptor.forClass(GuiaRegistrada.class);
        verify(publicador).publicarGuiaRegistrada(captor.capture());

        GuiaRegistrada evento = captor.getValue();
        assertThat(evento.numero()).isEqualTo("GR-20260101-TEST0001");
        assertThat(evento.cliente()).isEqualTo("YOBEL SCM");
        assertThat(evento.ocurridoEn()).isNotNull();
    }

    @Test
    @DisplayName("Si los datos son invalidos, no guarda ni publica nada")
    void noPublicaSiFallaLaValidacion() {
        when(generadorNumero.siguiente()).thenReturn("GR-20260101-TEST0002");

        var comando = new RegistrarGuiaComando(
                "", "LIMA", new BigDecimal("10"), null);

        assertThatThrownBy(() -> servicio.registrar(comando))
                .isInstanceOf(IllegalArgumentException.class);

        verify(repositorio, never()).guardar(any());
        verify(publicador, never()).publicarGuiaRegistrada(any());
    }

    @Test
    @DisplayName("Buscar una guia inexistente lanza GuiaNoEncontradaException")
    void guiaInexistente() {
        when(repositorio.buscarPorNumero("GR-NO-EXISTE")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.buscar("GR-NO-EXISTE"))
                .isInstanceOf(GuiaNoEncontradaException.class)
                .hasMessageContaining("GR-NO-EXISTE");
    }

    @Test
    @DisplayName("Cambiar estado persiste la guia actualizada")
    void cambiaEstado() {
        GuiaRemision guia = GuiaRemision.registrar("GR-1", "YOBEL", "LIMA",
                new BigDecimal("10"), tarifa, null);

        when(repositorio.buscarPorNumero("GR-1")).thenReturn(Optional.of(guia));
        when(repositorio.guardar(any(GuiaRemision.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        GuiaRemision resultado = servicio.cambiarEstado("GR-1", EstadoGuia.EN_RUTA);

        assertThat(resultado.estado()).isEqualTo(EstadoGuia.EN_RUTA);
        verify(repositorio).guardar(guia);
    }
}
