package com.jgc.transport.infrastructure.web;

import com.jgc.transport.application.GuiaServicio;
import com.jgc.transport.application.RegistrarGuiaComando;
import com.jgc.transport.domain.EstadoGuia;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Adaptador de entrada.
 *
 * Diferencias con el controlador del monolito:
 *  - DTOs tipados con validacion, en vez de Map<String,Object>.
 *  - Codigos HTTP correctos: 201 al crear, 404 si no existe, 409 en conflicto.
 *  - Listado paginado.
 *  - Documentado con OpenAPI en /swagger-ui.html
 */
@RestController
@RequestMapping("/api/v1/guias")
@Validated
@Tag(name = "Guias de remision", description = "Proceso de transporte (TRA)")
public class GuiaController {

    private final GuiaServicio servicio;

    public GuiaController(GuiaServicio servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @Operation(summary = "Registra una guia y publica el evento GuiaRegistrada")
    public ResponseEntity<GuiaResponse> registrar(@Valid @RequestBody RegistrarGuiaRequest request) {

        var guia = servicio.registrar(new RegistrarGuiaComando(
                request.cliente(), request.destino(),
                request.kilometros(), request.observaciones()));

        return ResponseEntity
                .created(URI.create("/api/v1/guias/" + guia.numero()))
                .body(GuiaResponse.de(guia));
    }

    @GetMapping("/{numero}")
    @Operation(summary = "Consulta una guia por su numero")
    public GuiaResponse buscar(@PathVariable String numero) {
        return GuiaResponse.de(servicio.buscar(numero));
    }

    @GetMapping
    @Operation(summary = "Lista guias por estado, con paginacion")
    public PaginaResponse<GuiaResponse> listar(
            @RequestParam(defaultValue = "REGISTRADA") EstadoGuia estado,
            @RequestParam(defaultValue = "0") @Min(0) int pagina,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int tamanio) {

        List<GuiaResponse> contenido = servicio.listar(estado, pagina, tamanio)
                .stream()
                .map(GuiaResponse::de)
                .toList();

        return PaginaResponse.de(contenido, pagina, tamanio, servicio.contar(estado));
    }

    @PatchMapping("/{numero}/estado")
    @Operation(summary = "Cambia el estado respetando la maquina de estados del dominio")
    public GuiaResponse cambiarEstado(@PathVariable String numero,
                                      @Valid @RequestBody CambiarEstadoRequest request) {
        return GuiaResponse.de(servicio.cambiarEstado(numero, request.estado()));
    }
}
