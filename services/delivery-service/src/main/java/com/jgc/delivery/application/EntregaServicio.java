package com.jgc.delivery.application;

import com.jgc.delivery.domain.EntregaNoEncontradaException;
import com.jgc.delivery.domain.EstadoEntrega;
import com.jgc.delivery.domain.PruebaEntrega;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EntregaServicio {

    private static final Logger log = LoggerFactory.getLogger(EntregaServicio.class);

    private final EntregaRepositorio repositorio;
    private final AlmacenEvidencias almacen;

    public EntregaServicio(EntregaRepositorio repositorio, AlmacenEvidencias almacen) {
        this.repositorio = repositorio;
        this.almacen = almacen;
    }

    /**
     * Se invoca al consumir el evento GuiaRegistrada.
     *
     * Es idempotente a proposito: Kafka garantiza "al menos una vez", asi que
     * el mismo evento puede llegar dos veces tras un rebalanceo. Si ya existe
     * la entrega, no hace nada en lugar de duplicar el registro.
     */
    @Transactional
    public void crearDesdeGuia(String numeroGuia, String cliente, String destino) {
        if (repositorio.existePorGuia(numeroGuia)) {
            log.debug("Evento duplicado para la guia {}, se ignora", numeroGuia);
            return;
        }

        repositorio.guardar(PruebaEntrega.desdeGuia(numeroGuia, cliente, destino));
        log.info("Entrega pendiente creada para la guia {}", numeroGuia);
    }

    @Transactional
    public PruebaEntrega confirmar(ConfirmarEntregaComando comando) {
        PruebaEntrega entrega = repositorio.buscarPorGuia(comando.numeroGuia())
                .orElseThrow(() -> new EntregaNoEncontradaException(comando.numeroGuia()));

        String url = null;
        if (comando.evidencia() != null && comando.evidencia().length > 0) {
            url = almacen.guardar(comando.numeroGuia(),
                    comando.evidencia(), comando.nombreArchivoEvidencia());
        }

        entrega.confirmarEntrega(comando.receptor(), comando.documento(), url);
        return repositorio.guardar(entrega);
    }

    @Transactional
    public PruebaEntrega rechazar(String numeroGuia, String motivo) {
        PruebaEntrega entrega = repositorio.buscarPorGuia(numeroGuia)
                .orElseThrow(() -> new EntregaNoEncontradaException(numeroGuia));

        entrega.rechazar(motivo);
        return repositorio.guardar(entrega);
    }

    @Transactional(readOnly = true)
    public PruebaEntrega buscar(String numeroGuia) {
        return repositorio.buscarPorGuia(numeroGuia)
                .orElseThrow(() -> new EntregaNoEncontradaException(numeroGuia));
    }

    @Transactional(readOnly = true)
    public List<PruebaEntrega> listar(EstadoEntrega estado, int pagina, int tamanio) {
        return repositorio.listar(estado, pagina, tamanio);
    }

    @Transactional(readOnly = true)
    public long contar(EstadoEntrega estado) {
        return repositorio.contar(estado);
    }
}
