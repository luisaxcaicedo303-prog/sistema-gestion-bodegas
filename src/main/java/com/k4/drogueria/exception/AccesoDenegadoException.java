package com.k4.drogueria.exception;

// el usuario no tiene permiso para esto: el manejador responde 403 con este mensaje
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
