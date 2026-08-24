package com.jgc.delivery.infrastructure.web;

import com.jgc.delivery.application.ConfirmarEntregaComando;
import com.jgc.delivery.application.EntregaServicio;
import com.jgc.delivery.domain.EstadoEntrega;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/entregas")
@Validated
@Tag(name = "Sustento de entrega", description = "Proceso POD (Proof of Delivery)")
public class EntregaController {

    private final EntregaServicio servicio;

    public EntregaController(EntregaServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/{numeroGuia}")
    @Operation(summary = "Consulta el sustento de entrega de una guia")
    public EntregaResponse buscar(@PathVariable String numeroGuia) {
        return EntregaResponse.de(servicio.buscar(numeroGuia));
    }

    @GetMapping
    @Operation(summary = "Lista entregas por estado, con paginacion")
    public List<EntregaResponse> listar(
            @RequestParam(defaultValue = "PENDIENTE") EstadoEntrega estado,
            @RequestParam(defaultValue = "0") @Min(0) int pagina,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int tamanio) {

        return servicio.listar(estado, pagina, tamanio).stream()
                .map(EntregaResponse::de)
                .toList();
    }

    @PostMapping("/{numeroGuia}/confirmar")
    @Operation(summary = "Confirma la entrega sin adjuntar evidencia")
    public EntregaResponse confirmar(@PathVariable String numeroGuia,
                                     @Valid @RequestBody ConfirmarEntregaRequest request) {

        return EntregaResponse.de(servicio.confirmar(new ConfirmarEntregaComando(
                numeroGuia, request.receptor(), request.documento(), null, null)));
    }

    @PostMapping(value = "/{numeroGuia}/confirmar-con-evidencia",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Confirma la entrega adjuntando la foto o firma del receptor")
    public EntregaResponse confirmarConEvidencia(
            @PathVariable String numeroGuia,
            @RequestParam String receptor,
            @RequestParam(required = false) String documento,
            @RequestPart("evidencia") MultipartFile evidencia) {

        try {
            return EntregaResponse.de(servicio.confirmar(new ConfirmarEntregaComando(
                    numeroGuia, receptor, documento,
                    evidencia.getBytes(), evidencia.getOriginalFilename())));

        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el archivo de evidencia", e);
        }
    }

    @PostMapping("/{numeroGuia}/rechazar")
    @Operation(summary = "Registra un intento de entrega fallido")
    public EntregaResponse rechazar(@PathVariable String numeroGuia,
                                    @RequestParam String motivo) {
        return EntregaResponse.de(servicio.rechazar(numeroGuia, motivo));
    }
}
