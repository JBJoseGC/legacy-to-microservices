package com.jgc.transport.infrastructure.web;

import com.jgc.transport.domain.EstadoGuia;
import jakarta.validation.constraints.NotNull;

public record CambiarEstadoRequest(@NotNull EstadoGuia estado) {
}
