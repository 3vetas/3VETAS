package com.api.tresvetas.usuarios.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * Representa DTO de respuesta PersonaResponseDTO del dominio usuarios. Su comportamiento se define por sus operaciones y relaciones declaradas en esta clase.
 *
     * @param id valor incluido en la respuesta
     * @param nombre valor incluido en la respuesta
     * @param apellidos valor incluido en la respuesta
     * @param telefono valor incluido en la respuesta
     * @param dni valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
        "id",
        "nombre",
        "apellidos",
        "telefono",
        "dni"
})
/**
 * Ejecuta la operación PersonaResponseDTO definida por este componente.
     * @param id parámetro de la operación
     * @param nombre parámetro de la operación
     * @param apellidos parámetro de la operación
     * @param telefono parámetro de la operación
     * @param dni parámetro de la operación
 */
public record PersonaResponseDTO(
        Integer id,
        String nombre,
        String apellidos,
        String telefono,
        String dni
) {
}
