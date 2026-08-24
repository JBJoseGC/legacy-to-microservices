package com.jgc.delivery.domain;

import java.time.Instant;

/**
 * Sustento de entrega (Proof of Delivery).
 *
 * En el monolito, esta logica compartia clase con el transporte: cualquier
 * cambio en POD obligaba a redesplegar tambien el proceso de transporte.
 * Aqui es un servicio aparte, con su propia base de datos y su propio ciclo
 * de despliegue. Se entera de las guias nuevas por un evento de Kafka, no
 * por una llamada directa.
 */
public class PruebaEntrega {

    private Long id;
    private final String numeroGuia;
    private final String cliente;
    private final String destino;
    private EstadoEntrega estado;
    private String receptor;
    private String documento;
    private String urlEvidencia;
    private Instant entregadoEn;
    private final Instant creadoEn;

    private PruebaEntrega(Long id, String numeroGuia, String cliente, String destino,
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

    /** Se crea al recibir el evento GuiaRegistrada desde transport-service. */
    public static PruebaEntrega desdeGuia(String numeroGuia, String cliente, String destino) {
        if (numeroGuia == null || numeroGuia.isBlank()) {
            throw new IllegalArgumentException("El numero de guia es obligatorio");
        }
        return new PruebaEntrega(null, numeroGuia, cliente, destino,
                EstadoEntrega.PENDIENTE, null, null, null, null, Instant.now());
    }

    public static PruebaEntrega rehidratar(Long id, String numeroGuia, String cliente,
                                           String destino, EstadoEntrega estado, String receptor,
                                           String documento, String urlEvidencia,
                                           Instant entregadoEn, Instant creadoEn) {
        return new PruebaEntrega(id, numeroGuia, cliente, destino, estado,
                receptor, documento, urlEvidencia, entregadoEn, creadoEn);
    }

    /**
     * El monolito comparaba estados con strings y permitia entregar dos veces
     * la misma guia si dos usuarios pulsaban a la vez. Aqui la regla es
     * explicita y esta cubierta por tests.
     */
    public void confirmarEntrega(String receptor, String documento, String urlEvidencia) {
        if (!this.estado.puedeTransicionarA(EstadoEntrega.ENTREGADA)) {
            throw new EntregaYaProcesadaException(this.numeroGuia, this.estado);
        }
        if (receptor == null || receptor.isBlank()) {
            throw new IllegalArgumentException("El receptor es obligatorio");
        }

        this.estado = EstadoEntrega.ENTREGADA;
        this.receptor = receptor;
        this.documento = documento;
        this.urlEvidencia = urlEvidencia;
        this.entregadoEn = Instant.now();
    }

    public void rechazar(String motivo) {
        if (!this.estado.puedeTransicionarA(EstadoEntrega.RECHAZADA)) {
            throw new EntregaYaProcesadaException(this.numeroGuia, this.estado);
        }
        this.estado = EstadoEntrega.RECHAZADA;
        this.receptor = motivo;
        this.entregadoEn = Instant.now();
    }

    public void asignarId(Long id) { this.id = id; }

    public Long id() { return id; }
    public String numeroGuia() { return numeroGuia; }
    public String cliente() { return cliente; }
    public String destino() { return destino; }
    public EstadoEntrega estado() { return estado; }
    public String receptor() { return receptor; }
    public String documento() { return documento; }
    public String urlEvidencia() { return urlEvidencia; }
    public Instant entregadoEn() { return entregadoEn; }
    public Instant creadoEn() { return creadoEn; }
}
