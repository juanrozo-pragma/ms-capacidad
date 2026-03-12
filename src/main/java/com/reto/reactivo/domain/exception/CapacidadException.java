package com.reto.reactivo.domain.exception;

public class CapacidadException extends RuntimeException {

    public CapacidadException(String message) {
        super(message);
    }

    public CapacidadException(String message, Throwable cause) {
        super(message, cause);
    }
}
