package com.jgc.monolith.legacy;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador del monolito.
 *
 * PROBLEMA 16 -- Recibe y devuelve Map<String,Object>. Sin DTOs, sin
 * validacion declarativa y sin contrato: no se puede generar documentacion
 * OpenAPI util ni versionar la API.
 *
 * PROBLEMA 17 -- Siempre responde HTTP 200, incluso cuando hay error. El
 * consumidor tiene que inspeccionar el cuerpo para saber si algo fallo.
 */
@RestController
@RequestMapping("/api")
public class LogisticaController {

    private final LogisticaService service;

    public LogisticaController(LogisticaService service) {
        this.service = service;
    }

    @PostMapping("/guias")
    public Map<String, Object> registrarGuia(@RequestBody Map<String, Object> body) {
        return service.registrarGuia(
                (String) body.get("cliente"),
                (String) body.get("destino"),
                Double.parseDouble(String.valueOf(body.get("kilometros"))),
                (String) body.get("observaciones"));
    }

    @PostMapping("/entregas")
    public Map<String, Object> registrarEntrega(@RequestBody Map<String, Object> body) {
        return service.registrarEntrega(
                (String) body.get("numeroGuia"),
                (String) body.get("receptor"),
                (String) body.get("dni"));
    }

    @GetMapping("/guias")
    public List<Map<String, Object>> listar() {
        return service.listarGuias();
    }
}
