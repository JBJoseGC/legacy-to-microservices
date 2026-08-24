package com.jgc.delivery.infrastructure.persistence;

import com.jgc.delivery.application.EntregaRepositorio;
import com.jgc.delivery.domain.EstadoEntrega;
import com.jgc.delivery.domain.PruebaEntrega;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
public class EntregaRepositorioJpa implements EntregaRepositorio {

    private final EntregaJpaRepository jpa;

    public EntregaRepositorioJpa(EntregaJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public PruebaEntrega guardar(PruebaEntrega entrega) {
        EntregaEntity entity = new EntregaEntity(
                entrega.id(), entrega.numeroGuia(), entrega.cliente(), entrega.destino(),
                entrega.estado(), entrega.receptor(), entrega.documento(),
                entrega.urlEvidencia(), entrega.entregadoEn(), entrega.creadoEn());

        return aDominio(jpa.save(entity));
    }

    @Override
    public Optional<PruebaEntrega> buscarPorGuia(String numeroGuia) {
        return jpa.findByNumeroGuia(numeroGuia).map(EntregaRepositorioJpa::aDominio);
    }

    @Override
    public boolean existePorGuia(String numeroGuia) {
        return jpa.existsByNumeroGuia(numeroGuia);
    }

    @Override
    public List<PruebaEntrega> listar(EstadoEntrega estado, int pagina, int tamanio) {
        var request = PageRequest.of(pagina, tamanio, Sort.by(Sort.Direction.DESC, "creadoEn"));
        return jpa.findByEstado(estado, request)
                .map(EntregaRepositorioJpa::aDominio)
                .getContent();
    }

    @Override
    public long contar(EstadoEntrega estado) {
        return jpa.countByEstado(estado);
    }

    private static PruebaEntrega aDominio(EntregaEntity e) {
        return PruebaEntrega.rehidratar(
                e.getId(), e.getNumeroGuia(), e.getCliente(), e.getDestino(), e.getEstado(),
                e.getReceptor(), e.getDocumento(), e.getUrlEvidencia(),
                e.getEntregadoEn(), e.getCreadoEn());
    }
}
