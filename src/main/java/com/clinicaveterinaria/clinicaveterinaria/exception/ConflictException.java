package com.clinicaveterinaria.clinicaveterinaria.exception;

/** La operación choca con el estado actual de los datos, por ejemplo un DNI repetido (HTTP 409). */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
