package com.jgc.transport.infrastructure.web;

import java.util.List;

public record PaginaResponse<T>(
        List<T> contenido,
        int pagina,
        int tamanio,
        long total,
        int totalPaginas) {

    public static <T> PaginaResponse<T> de(List<T> contenido, int pagina, int tamanio, long total) {
        int totalPaginas = tamanio == 0 ? 0 : (int) Math.ceil((double) total / tamanio);
        return new PaginaResponse<>(contenido, pagina, tamanio, total, totalPaginas);
    }
}
