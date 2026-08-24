package com.jgc.transport.infrastructure.persistence;

import com.jgc.transport.domain.EstadoGuia;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuiaJpaRepository extends JpaRepository<GuiaEntity, Long> {

    Optional<GuiaEntity> findByNumero(String numero);

    Page<GuiaEntity> findByEstado(EstadoGuia estado, Pageable pageable);

    long countByEstado(EstadoGuia estado);
}
