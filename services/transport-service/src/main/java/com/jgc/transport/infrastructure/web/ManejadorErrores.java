package com.jgc.transport.infrastructure.web;

import com.jgc.transport.domain.GuiaNoEncontradaException;
import com.jgc.transport.domain.TransicionInvalidaException;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Manejo centralizado de errores con RFC 7807 (ProblemDetail).
 *
 * El monolito tragaba las excepciones con printStackTrace y devolvia
 * HTTP 200 con un Map que traia la clave "error". El cliente no tenia
 * forma limpia de distinguir exito de fallo.
 */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(GuiaNoEncontradaException.class)
    public ProblemDetail noEncontrada(GuiaNoEncontradaException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, ex.getMessage());
        problema.setTitle("Guia no encontrada");
        problema.setType(URI.create("https://api.jgc.com/errores/guia-no-encontrada"));
        return problema;
    }

    @ExceptionHandler(TransicionInvalidaException.class)
    public ProblemDetail transicionInvalida(TransicionInvalidaException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, ex.getMessage());
        problema.setTitle("Transicion de estado invalida");
        problema.setType(URI.create("https://api.jgc.com/errores/transicion-invalida"));
        problema.setProperty("numeroGuia", ex.numeroGuia());
        return problema;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail argumentoInvalido(IllegalArgumentException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, ex.getMessage());
        problema.setTitle("Datos invalidos");
        return problema;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validacion(MethodArgumentNotValidException ex) {
        ProblemDetail problema = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problema.setTitle("Error de validacion");

        ex.getBindingResult().getFieldErrors().forEach(error ->
                problema.setProperty(error.getField(), error.getDefaultMessage()));

        return problema;
    }
}
