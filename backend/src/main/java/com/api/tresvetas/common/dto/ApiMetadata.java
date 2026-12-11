package com.api.tresvetas.common.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.time.Instant;

/**
 * Describe el componente ApiMetadata del dominio common y su papel en la API.
 *
     * @param timestamp valor incluido en la respuesta
     * @param status valor incluido en la respuesta
     * @param path valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({"timestamp", "status", "path"})
/**
 * Ejecuta la operación ApiMetadata definida por este componente.
     * @param timestamp parámetro de la operación
     * @param status parámetro de la operación
     * @param path parámetro de la operación
 */
public record ApiMetadata(
        Instant timestamp,
        int status,
        String path
) {
}