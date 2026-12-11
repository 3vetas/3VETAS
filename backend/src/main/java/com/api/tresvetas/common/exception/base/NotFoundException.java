package com.api.tresvetas.common.exception.base;

/**
 * Describe el NotFoundException, excepción base de common, dentro de la API.
 *
 * @author Jabier Zurro Aduriz
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}