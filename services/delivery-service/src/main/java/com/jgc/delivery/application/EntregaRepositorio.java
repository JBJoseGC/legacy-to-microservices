package com.jgc.delivery.application;

import com.jgc.delivery.domain.EstadoEntrega;
import com.jgc.delivery.domain.PruebaEntrega;
import java.util.List;
import java.util.Optional;

public interface EntregaRepositorio {

    PruebaEntrega guardar(PruebaEntrega entrega);

    Optional<PruebaEntrega> buscarPorGuia(String numeroGuia);

    boolean existePorGuia(String numeroGuia);

    List<PruebaEntrega> listar(EstadoEntrega estado, int pagina, int tamanio);

    long contar(EstadoEntrega estado);
}
