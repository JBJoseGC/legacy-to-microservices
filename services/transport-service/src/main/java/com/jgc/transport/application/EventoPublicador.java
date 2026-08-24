package com.jgc.transport.application;

/**
 * Puerto de salida hacia el bus de eventos.
 *
 * El monolito enviaba el correo de forma sincrona dentro de la transaccion:
 * si el SMTP tardaba, el usuario esperaba. Aqui solo se publica un evento y
 * quien quiera reaccionar lo hace por su cuenta.
 */
public interface EventoPublicador {

    void publicarGuiaRegistrada(GuiaRegistrada evento);
}
