package com.k4.drogueria.exception;

// algo ya existe o esta en uso: el manejador responde 409
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}