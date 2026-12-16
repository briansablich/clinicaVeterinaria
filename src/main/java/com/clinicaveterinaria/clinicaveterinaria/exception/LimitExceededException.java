package com.clinicaveterinaria.clinicaveterinaria.exception;

/** Se alcanzó el máximo de registros permitido en la demo pública (HTTP 409). */
public class LimitExceededException extends RuntimeException {

    public LimitExceededException(String message) {
        super(message);
    }
}
