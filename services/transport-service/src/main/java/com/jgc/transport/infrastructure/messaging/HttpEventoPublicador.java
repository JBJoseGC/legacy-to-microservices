package com.jgc.transport.infrastructure.messaging;

import com.jgc.transport.application.EventoPublicador;
import com.jgc.transport.application.GuiaRegistrada;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Adaptador alternativo del puerto EventoPublicador, activo solo en el
 * perfil "local".
 *
 * Sirve para correr el proyecto sin Kafka, pero sobre todo demuestra el
 * beneficio concreto de la arquitectura hexagonal: se cambia el mecanismo
 * de comunicacion entre servicios y ni GuiaServicio ni el dominio se
 * enteran. Ninguna linea del caso de uso cambia.
 *
 * Aclaracion importante para la entrevista: HTTP NO es equivalente a Kafka.
 * Aqui transporte queda acoplado a que delivery este disponible; si delivery
 * esta caido, el registro de la guia falla. Con eventos, el mensaje espera
 * en el topic. Por eso este adaptador es solo para desarrollo local.
 */
@Component
@Profile("local")
public class HttpEventoPublicador implements EventoPublicador {

    private static final Logger log = LoggerFactory.getLogger(HttpEventoPublicador.class);

    private final RestClient restClient;

    public HttpEventoPublicador(@Value("${app.delivery.url}") String urlDelivery) {
        this.restClient = RestClient.builder().baseUrl(urlDelivery).build();
    }

    @Override
    public void publicarGuiaRegistrada(GuiaRegistrada evento) {
        try {
            restClient.post()
                    .uri("/api/v1/entregas/internas/guia-registrada")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(evento)
                    .retrieve()
                    .toBodilessEntity();

            log.info("Evento GuiaRegistrada enviado por HTTP: {}", evento.numero());

        } catch (Exception e) {
            // En local no se corta el flujo si delivery no esta levantado:
            // permite probar transporte de forma aislada.
            log.warn("No se pudo notificar a delivery-service la guia {}: {}",
                    evento.numero(), e.getMessage());
        }
    }
}
