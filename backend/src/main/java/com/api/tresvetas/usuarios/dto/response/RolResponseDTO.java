package com.api.tresvetas.usuarios.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 *
 *
     * @param id valor incluido en la respuesta
     * @param nombre valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
        "id",
        "nombre"
})
/**
 * Ejecuta la operación RolResponseDTO definida por este componente.
     * @param id parámetro de la operación
     * @param nombre parámetro de la operación
 */
public record RolResponseDTO(
        Integer id,
        String nombre
) {
}