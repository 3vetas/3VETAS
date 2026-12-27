package com.api.tresvetas.catalogo.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * Describe el DTO de respuesta TipoTableroResponseDTO del dominio catalogo y su papel en la API.
 *
     * @param id valor incluido en la respuesta
     * @param nombre valor incluido en la respuesta
     * @param descripcion valor incluido en la respuesta
     * @param imagen valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
    "id",
    "nombre",
    "descripcion",
    "imagen"
})
/**
 * Ejecuta la operación TipoTableroResponseDTO definida por este componente.
     * @param id parámetro de la operación
     * @param nombre parámetro de la operación
     * @param descripcion parámetro de la operación
     * @param imagen parámetro de la operación
 */
public record TipoTableroResponseDTO(
        Integer id,
        String nombre,
        String descripcion,
        String imagen
) {
}