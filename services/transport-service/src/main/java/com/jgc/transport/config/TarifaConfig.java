package com.jgc.transport.config;

import com.jgc.transport.domain.Tarifa;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Las tarifas salen de application.yml en lugar de estar como constantes
 * compiladas. Cambiar un valor ya no exige recompilar el sistema entero.
 */
@Configuration
public class TarifaConfig {

    @Bean
    public Tarifa politicaTarifa(
            @Value("${app.tarifa.base}") BigDecimal base,
            @Value("${app.tarifa.por-kilometro}") BigDecimal porKilometro,
            @Value("${app.tarifa.recargo-lima}") BigDecimal recargoLima) {

        return new Tarifa(base, porKilometro, recargoLima);
    }
}
