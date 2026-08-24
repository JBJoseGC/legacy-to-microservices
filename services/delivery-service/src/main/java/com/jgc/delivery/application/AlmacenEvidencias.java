package com.jgc.delivery.application;

/**
 * Puerto para guardar la foto o firma del sustento de entrega.
 *
 * La implementacion por defecto escribe en disco local para que el proyecto
 * corra sin credenciales de nube. En produccion se cambia por un adaptador
 * de OCI Object Storage o Amazon S3 sin tocar el caso de uso: eso es
 * inversion de dependencias en la practica.
 */
public interface AlmacenEvidencias {

    String guardar(String numeroGuia, byte[] contenido, String nombreArchivo);
}
