package com.api.tresvetas.common.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * Representa componente ApiInfoResponseDTO del dominio common. Su comportamiento se define por sus operaciones y relaciones declaradas en esta clase.
 *
     * @param service valor incluido en la respuesta
     * @param version valor incluido en la respuesta
     * @param description valor incluido en la respuesta
     * @param author valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
    "service",
    "version",
    "description",
    "author"
})
/**
 * Ejecuta la operación ApiInfoResponseDTO definida por este componente.
     * @param service parámetro de la operación
     * @param version parámetro de la operación
     * @param description parámetro de la operación
     * @param author parámetro de la operación
 */
public record ApiInfoResponseDTO(
        String service,
        String version,
        String description,
        String author
) {
}