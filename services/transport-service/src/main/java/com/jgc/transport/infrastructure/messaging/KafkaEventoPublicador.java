package com.jgc.transport.infrastructure.messaging;

import com.jgc.transport.application.EventoPublicador;
import com.jgc.transport.application.GuiaRegistrada;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Adaptador de salida hacia Kafka.
 *
 * En el monolito, la notificacion era una llamada bloqueante dentro de la
 * transaccion: 150 ms de SMTP que el usuario esperaba, y si el correo fallaba
 * se perdia la guia. Aqui se publica un evento y delivery-service reacciona
 * cuando puede. Transporte no sabe ni le importa quien escucha.
 */
// Adaptador por defecto. En el perfil "local" se usa HttpEventoPublicador,
// que no necesita un broker corriendo.
@Component
@Profile("!local")
public class KafkaEventoPublicador implements EventoPublicador {

    private static final Logger log = LoggerFactory.getLogger(KafkaEventoPublicador.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;

    public KafkaEventoPublicador(KafkaTemplate<String, Object> kafkaTemplate,
                                 @Value("${app.kafka.topic-guia-registrada}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void publicarGuiaRegistrada(GuiaRegistrada evento) {
        // La clave es el numero de guia: garantiza orden por guia dentro
        // de la particion, que es lo que importa para la maquina de estados.
        kafkaTemplate.send(topic, evento.numero(), evento)
                .whenComplete((resultado, error) -> {
                    if (error != null) {
                        log.error("No se pudo publicar GuiaRegistrada {}", evento.numero(), error);
                    } else {
                        log.info("Evento GuiaRegistrada publicado: {}", evento.numero());
                    }
                });
    }
}
