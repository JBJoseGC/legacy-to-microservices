package com.jgc.transport.infrastructure.persistence;

import com.jgc.transport.application.GuiaRepositorio;
import com.jgc.transport.domain.EstadoGuia;
import com.jgc.transport.domain.GuiaRemision;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

/** Adaptador de salida: implementa el puerto usando Spring Data JPA. */
@Repository
public class GuiaRepositorioJpa implements GuiaRepositorio {

    private final GuiaJpaRepository jpa;

    public GuiaRepositorioJpa(GuiaJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public GuiaRemision guardar(GuiaRemision guia) {
        GuiaEntity guardada = jpa.save(GuiaMapper.aEntity(guia));
        return GuiaMapper.aDominio(guardada);
    }

    @Override
    public Optional<GuiaRemision> buscarPorNumero(String numero) {
        return jpa.findByNumero(numero).map(GuiaMapper::aDominio);
    }

    @Override
    public List<GuiaRemision> listar(EstadoGuia estado, int pagina, int tamanio) {
        var request = PageRequest.of(pagina, tamanio, Sort.by(Sort.Direction.DESC, "creadoEn"));
        return jpa.findByEstado(estado, request)
                .map(GuiaMapper::aDominio)
                .getContent();
    }

    @Override
    public long contar(EstadoGuia estado) {
        return jpa.countByEstado(estado);
    }
}
