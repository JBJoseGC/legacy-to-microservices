package com.jgc.delivery.infrastructure.persistence;

import com.jgc.delivery.domain.EstadoEntrega;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "prueba_entrega")
public class EntregaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_guia", nullable = false, unique = true, length = 40)
    private String numeroGuia;

    @Column(nullable = false, length = 150)
    private String cliente;

    @Column(nullable = false, length = 150)
    private String destino;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoEntrega estado;

    @Column(length = 150)
    private String receptor;

    @Column(length = 20)
    private String documento;

    @Column(name = "url_evidencia", length = 500)
    private String urlEvidencia;

    @Column(name = "entregado_en")
    private Instant entregadoEn;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn;

    protected EntregaEntity() {
    }

    public EntregaEntity(Long id, String numeroGuia, String cliente, String destino,
                         EstadoEntrega estado, String receptor, String documento,
                         String urlEvidencia, Instant entregadoEn, Instant creadoEn) {
        this.id = id;
        this.numeroGuia = numeroGuia;
        this.cliente = cliente;
        this.destino = destino;
        this.estado = estado;
        this.receptor = receptor;
        this.documento = documento;
        this.urlEvidencia = urlEvidencia;
        this.entregadoEn = entregadoEn;
        this.creadoEn = creadoEn;
    }

    public Long getId() { return id; }
    public String getNumeroGuia() { return numeroGuia; }
    public String getCliente() { return cliente; }
    public String getDestino() { return destino; }
    public EstadoEntrega getEstado() { return estado; }
    public String getReceptor() { return receptor; }
    public String getDocumento() { return documento; }
    public String getUrlEvidencia() { return urlEvidencia; }
    public Instant getEntregadoEn() { return entregadoEn; }
    public Instant getCreadoEn() { return creadoEn; }
}
