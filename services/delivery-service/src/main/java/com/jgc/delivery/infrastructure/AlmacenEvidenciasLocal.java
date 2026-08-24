package com.jgc.delivery.infrastructure;

import com.jgc.delivery.application.AlmacenEvidencias;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Implementacion por defecto: escribe en disco local.
 *
 * Se eligio asi para que el proyecto arranque sin credenciales de nube.
 * Para migrar a OCI Object Storage o Amazon S3 basta con crear otra clase
 * que implemente AlmacenEvidencias; ni el caso de uso ni el dominio cambian.
 * Ese es el beneficio concreto de programar contra interfaces.
 */
@Component
public class AlmacenEvidenciasLocal implements AlmacenEvidencias {

    private final Path directorio;

    public AlmacenEvidenciasLocal(@Value("${app.evidencias.ruta:./evidencias}") String ruta) {
        this.directorio = Path.of(ruta);
    }

    @Override
    public String guardar(String numeroGuia, byte[] contenido, String nombreArchivo) {
        try {
            Path carpeta = directorio.resolve(numeroGuia);
            Files.createDirectories(carpeta);

            String extension = extraerExtension(nombreArchivo);
            String nombreFinal = UUID.randomUUID() + extension;

            Path destino = carpeta.resolve(nombreFinal);
            Files.write(destino, contenido);

            return destino.toUri().toString();

        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar la evidencia de " + numeroGuia, e);
        }
    }

    private String extraerExtension(String nombreArchivo) {
        if (nombreArchivo == null) {
            return "";
        }
        int punto = nombreArchivo.lastIndexOf('.');
        return punto >= 0 ? nombreArchivo.substring(punto) : "";
    }
}
