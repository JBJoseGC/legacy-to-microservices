package com.jgc.transport.application;

import com.jgc.transport.domain.EstadoGuia;
import com.jgc.transport.domain.GuiaRemision;
import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida.
 *
 * El caso de uso depende de esta interfaz, no de JPA. Esa es la "D" de SOLID
 * (inversion de dependencias): el dominio define el contrato y la
 * infraestructura lo implementa. Cambiar Postgres por Mongo no toca el nucleo.
 */
public interface GuiaRepositorio {

    GuiaRemision guardar(GuiaRemision guia);

    Optional<GuiaRemision> buscarPorNumero(String numero);

    /** Paginado desde el dia uno: el monolito hacia SELECT * sin limite. */
    List<GuiaRemision> listar(EstadoGuia estado, int pagina, int tamanio);

    long contar(EstadoGuia estado);
}
