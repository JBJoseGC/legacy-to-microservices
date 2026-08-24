package com.jgc.delivery.infrastructure.web;

import com.jgc.delivery.application.EntregaServicio;
import com.jgc.delivery.infrastructure.messaging.GuiaRegistradaEvento;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Puerta de entrada alternativa, activa solo en el perfil "local".
 *
 * Recibe por HTTP el mismo evento que en produccion llega por Kafka, y
 * llama al mismo caso de uso. El servicio de aplicacion es identico en
 * ambos modos: solo cambia el adaptador que lo invoca.
 *
 * En un despliegue real este endpoint no deberia existir, o deberia estar
 * protegido y accesible solo desde la red interna.
 */
@RestController
@RequestMapping("/api/v1/entregas/internas")
@Profile("local")
@Tag(name = "Interno (solo perfil local)")
public class EntregaInternaController {

    private final EntregaServicio servicio;

    public EntregaInternaController(EntregaServicio servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/guia-registrada")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Sustituye al consumidor de Kafka cuando no hay broker")
    public void alRegistrarseUnaGuia(@RequestBody GuiaRegistradaEvento evento) {
        servicio.crearDesdeGuia(evento.numero(), evento.cliente(), evento.destino());
    }
}
