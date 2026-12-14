package com.api.tresvetas.common.exception.base;

/**
 * Describe el ConflictException, excepción base de common, dentro de la API.
 *
 * @author Jabier Zurro Aduriz
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}