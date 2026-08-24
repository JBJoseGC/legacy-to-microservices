package com.jgc.delivery.infrastructure.web;

import com.jgc.delivery.domain.EntregaNoEncontradaException;
import com.jgc.delivery.domain.EntregaYaProcesadaException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(EntregaNoEncontradaException.class)
    public ProblemDetail noEncontrada(EntregaNoEncontradaException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, ex.getMessage());
        problema.setTitle("Entrega no encontrada");
        return problema;
    }

    @ExceptionHandler(EntregaYaProcesadaException.class)
    public ProblemDetail yaProcesada(EntregaYaProcesadaException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, ex.getMessage());
        problema.setTitle("Entrega ya procesada");
        return problema;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail argumentoInvalido(IllegalArgumentException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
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
