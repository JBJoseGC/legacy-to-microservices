package com.jgc.transport.infrastructure.persistence;

import com.jgc.transport.domain.EstadoGuia;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Entidad JPA. Es un detalle de infraestructura, no el dominio.
 *
 * Mantenerlas separadas cuesta un mapper, pero evita que las anotaciones de
 * persistencia contaminen las reglas de negocio.
 */
@Entity
@Table(name = "guia_remision")
public class GuiaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String numero;

    @Column(nullable = false, length = 150)
    private String cliente;

    @Column(nullable = false, length = 150)
    private String destino;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal kilometros;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal tarifa;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoGuia estado;

    @Column(length = 500)
    private String observaciones;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn;

    @Column(name = "actualizado_en")
    private Instant actualizadoEn;

    protected GuiaEntity() {
        // requerido por JPA
    }

    public GuiaEntity(Long id, String numero, String cliente, String destino,
                      BigDecimal kilometros, BigDecimal tarifa, EstadoGuia estado,
                      String observaciones, Instant creadoEn, Instant actualizadoEn) {
        this.id = id;
        this.numero = numero;
        this.cliente = cliente;
        this.destino = destino;
        this.kilometros = kilometros;
        this.tarifa = tarifa;
        this.estado = estado;
        this.observaciones = observaciones;
        this.creadoEn = creadoEn;
        this.actualizadoEn = actualizadoEn;
    }

    public Long getId() { return id; }
    public String getNumero() { return numero; }
    public String getCliente() { return cliente; }
    public String getDestino() { return destino; }
    public BigDecimal getKilometros() { return kilometros; }
    public BigDecimal getTarifa() { return tarifa; }
    public EstadoGuia getEstado() { return estado; }
    public String getObservaciones() { return observaciones; }
    public Instant getCreadoEn() { return creadoEn; }
    public Instant getActualizadoEn() { return actualizadoEn; }
}
