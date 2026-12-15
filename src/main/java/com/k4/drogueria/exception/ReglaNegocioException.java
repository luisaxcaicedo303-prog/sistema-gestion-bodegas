package com.k4.drogueria.exception;

// se rompe una regla de negocio (sin stock, origen igual a destino): responde 400
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}