package com.jgc.transport.infrastructure.web;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * El monolito recibia un Map<String,Object> sin contrato. Aqui la validacion
 * es declarativa y OpenAPI puede documentar el endpoint automaticamente.
 */
public record RegistrarGuiaRequest(

        @NotBlank(message = "El cliente es obligatorio")
        @Size(max = 150)
        String cliente,

        @NotBlank(message = "El destino es obligatorio")
        @Size(max = 150)
        String destino,

        @NotNull(message = "Los kilometros son obligatorios")
        @DecimalMin(value = "0.01", message = "Los kilometros deben ser mayores a cero")
        BigDecimal kilometros,

        @Size(max = 500)
        String observaciones) {
}
