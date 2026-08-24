package com.jgc.delivery.infrastructure.persistence;

import com.jgc.delivery.domain.EstadoEntrega;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntregaJpaRepository extends JpaRepository<EntregaEntity, Long> {

    Optional<EntregaEntity> findByNumeroGuia(String numeroGuia);

    boolean existsByNumeroGuia(String numeroGuia);

    Page<EntregaEntity> findByEstado(EstadoEntrega estado, Pageable pageable);

    long countByEstado(EstadoEntrega estado);
}
