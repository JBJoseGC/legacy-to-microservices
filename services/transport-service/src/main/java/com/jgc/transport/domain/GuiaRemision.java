package com.jgc.transport.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Entidad de dominio. Sin anotaciones de JPA ni de Spring: es Java puro.
 *
 * Esa es la idea central de la arquitectura hexagonal. El dominio no sabe
 * que existe una base de datos ni un framework web, asi que se puede testear
 * en milisegundos y sobrevive a un cambio de tecnologia.
 */
public class GuiaRemision {

    private Long id;
    private final String numero;
    private final String cliente;
    private final String destino;
    private final BigDecimal kilometros;
    private final BigDecimal tarifa;
    private EstadoGuia estado;
    private final String observaciones;
    private final Instant creadoEn;
    private Instant actualizadoEn;

    private GuiaRemision(Long id, String numero, String cliente, String destino,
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

    /** Fabrica para una guia nueva: nace siempre valida y en estado REGISTRADA. */
    public static GuiaRemision registrar(String numero, String cliente, String destino,
                                         BigDecimal kilometros, Tarifa politicaTarifa,
                                         String observaciones) {

        Objects.requireNonNull(numero, "numero");
        if (cliente == null || cliente.isBlank()) {
            throw new IllegalArgumentException("El cliente es obligatorio");
        }
        if (destino == null || destino.isBlank()) {
            throw new IllegalArgumentException("El destino es obligatorio");
        }

        BigDecimal monto = politicaTarifa.calcular(kilometros, destino);

        return new GuiaRemision(null, numero, cliente, destino, kilometros, monto,
                EstadoGuia.REGISTRADA, observaciones, Instant.now(), null);
    }

    /** Reconstruye una guia existente al leerla de la base de datos. */
    public static GuiaRemision rehidratar(Long id, String numero, String cliente, String destino,
                                          BigDecimal kilometros, BigDecimal tarifa,
                                          EstadoGuia estado, String observaciones,
                                          Instant creadoEn, Instant actualizadoEn) {
        return new GuiaRemision(id, numero, cliente, destino, kilometros, tarifa,
                estado, observaciones, creadoEn, actualizadoEn);
    }

    /**
     * La regla de transicion vive aqui, no en el servicio ni en el controlador.
     * Es imposible dejar una guia en un estado invalido desde fuera.
     */
    public void cambiarEstado(EstadoGuia nuevoEstado) {
        if (!this.estado.puedeTransicionarA(nuevoEstado)) {
            throw new TransicionInvalidaException(this.numero, this.estado, nuevoEstado);
        }
        this.estado = nuevoEstado;
        this.actualizadoEn = Instant.now();
    }

    public void asignarId(Long id) {
        this.id = id;
    }

    public Long id() { return id; }
    public String numero() { return numero; }
    public String cliente() { return cliente; }
    public String destino() { return destino; }
    public BigDecimal kilometros() { return kilometros; }
    public BigDecimal tarifa() { return tarifa; }
    public EstadoGuia estado() { return estado; }
    public String observaciones() { return observaciones; }
    public Instant creadoEn() { return creadoEn; }
    public Instant actualizadoEn() { return actualizadoEn; }
}
