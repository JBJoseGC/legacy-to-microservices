package com.jgc.delivery.application;

public record ConfirmarEntregaComando(
        String numeroGuia,
        String receptor,
        String documento,
        byte[] evidencia,
        String nombreArchivoEvidencia) {
}
