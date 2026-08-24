package com.jgc.delivery.infrastructure.messaging;

import com.jgc.delivery.application.EntregaServicio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Adaptador de entrada por eventos.
 *
 * Este es el corazon de la arquitectura orientada a eventos. Transporte no
 * llama a entrega: publica un hecho ("se registro una guia") y entrega
 * reacciona. Si delivery-service esta caido, los eventos quedan en el topic
 * y se procesan al volver. En el monolito, una caida del modulo de entrega
 * tumbaba tambien el registro de guias.
 */
// En el perfil "local" no hay broker: el evento llega por HTTP a
// EntregaInternaController en lugar de por Kafka.
@Component
@Profile("!local")
public class GuiaRegistradaListener {

    private static final Logger log = LoggerFactory.getLogger(GuiaRegistradaListener.class);

    private final EntregaServicio servicio;

    public GuiaRegistradaListener(EntregaServicio servicio) {
        this.servicio = servicio;
    }

    @KafkaListener(
            topics = "${app.kafka.topic-guia-registrada}",
            groupId = "${spring.kafka.consumer.group-id}")
    public void alRegistrarseUnaGuia(GuiaRegistradaEvento evento) {
        log.info("Evento recibido: guia {} para {}", evento.numero(), evento.cliente());

        servicio.crearDesdeGuia(evento.numero(), evento.cliente(), evento.destino());
    }
}
