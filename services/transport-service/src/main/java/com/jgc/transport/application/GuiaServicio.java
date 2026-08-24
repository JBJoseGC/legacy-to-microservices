package com.jgc.transport.application;

import com.jgc.transport.domain.EstadoGuia;
import com.jgc.transport.domain.GuiaNoEncontradaException;
import com.jgc.transport.domain.GuiaRemision;
import com.jgc.transport.domain.Tarifa;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Caso de uso de transporte.
 *
 * Comparar con LogisticaService del monolito:
 *
 *  - Aquel metodo "Dios" hacia validar + calcular + armar SQL + persistir +
 *    notificar. Este solo orquesta; el calculo vive en Tarifa, las reglas de
 *    estado en GuiaRemision y la persistencia detras de un puerto.
 *  - Depende de interfaces (GuiaRepositorio, EventoPublicador), no de JPA ni
 *    de Kafka. Se puede testear con dobles, sin levantar infraestructura.
 *  - La transaccion es declarativa: si algo falla, no queda nada a medias.
 *  - La notificacion salio del flujo sincrono y ahora es un evento.
 */
@Service
public class GuiaServicio {

    private final GuiaRepositorio repositorio;
    private final EventoPublicador publicador;
    private final GeneradorNumeroGuia generadorNumero;
    private final Tarifa politicaTarifa;

    public GuiaServicio(GuiaRepositorio repositorio,
                        EventoPublicador publicador,
                        GeneradorNumeroGuia generadorNumero,
                        Tarifa politicaTarifa) {
        this.repositorio = repositorio;
        this.publicador = publicador;
        this.generadorNumero = generadorNumero;
        this.politicaTarifa = politicaTarifa;
    }

    @Transactional
    public GuiaRemision registrar(RegistrarGuiaComando comando) {

        GuiaRemision guia = GuiaRemision.registrar(
                generadorNumero.siguiente(),
                comando.cliente(),
                comando.destino(),
                comando.kilometros(),
                politicaTarifa,
                comando.observaciones());

        GuiaRemision guardada = repositorio.guardar(guia);

        // El evento se publica despues del commit (ver KafkaEventoPublicador).
        publicador.publicarGuiaRegistrada(GuiaRegistrada.de(
                guardada.numero(),
                guardada.cliente(),
                guardada.destino(),
                guardada.tarifa()));

        return guardada;
    }

    @Transactional
    public GuiaRemision cambiarEstado(String numero, EstadoGuia nuevoEstado) {
        GuiaRemision guia = repositorio.buscarPorNumero(numero)
                .orElseThrow(() -> new GuiaNoEncontradaException(numero));

        guia.cambiarEstado(nuevoEstado);
        return repositorio.guardar(guia);
    }

    @Transactional(readOnly = true)
    public GuiaRemision buscar(String numero) {
        return repositorio.buscarPorNumero(numero)
                .orElseThrow(() -> new GuiaNoEncontradaException(numero));
    }

    @Transactional(readOnly = true)
    public List<GuiaRemision> listar(EstadoGuia estado, int pagina, int tamanio) {
        return repositorio.listar(estado, pagina, tamanio);
    }

    @Transactional(readOnly = true)
    public long contar(EstadoGuia estado) {
        return repositorio.contar(estado);
    }
}
