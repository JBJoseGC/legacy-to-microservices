package com.jgc.transport.config;

import com.jgc.transport.application.GeneradorNumeroGuia;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Reemplaza el contador int mutable del monolito, que colisionaba bajo
 * concurrencia. Sin estado compartido: seguro con multiples instancias.
 */
@Component
public class GeneradorNumeroGuiaUuid implements GeneradorNumeroGuia {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Override
    public String siguiente() {
        String fecha = LocalDate.now().format(FORMATO);
        String sufijo = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "GR-%s-%s".formatted(fecha, sufijo);
    }
}
