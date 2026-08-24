package com.jgc.delivery.infrastructure.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConfirmarEntregaRequest(

        @NotBlank(message = "El receptor es obligatorio")
        @Size(max = 150)
        String receptor,

        @Size(max = 20)
        String documento) {
}
