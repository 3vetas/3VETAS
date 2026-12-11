package com.api.tresvetas.catalogo.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * Describe el DTO de respuesta AcabadoResponseDTO del dominio catalogo y su papel en la API.
 *
     * @param id valor incluido en la respuesta
     * @param familia valor incluido en la respuesta
     * @param nombre valor incluido en la respuesta
     * @param colorBase valor incluido en la respuesta
     * @param textura valor incluido en la respuesta
     * @param fabricante valor incluido en la respuesta
     * @param codFabricante valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
    "id",
    "familia",
    "nombre",
    "colorBase",
    "textura",
    "fabricante",
    "codFabricante"
})
/**
 * Ejecuta la operación AcabadoResponseDTO definida por este componente.
     * @param id parámetro de la operación
     * @param familia parámetro de la operación
     * @param nombre parámetro de la operación
     * @param colorBase parámetro de la operación
     * @param textura parámetro de la operación
     * @param fabricante parámetro de la operación
     * @param codFabricante parámetro de la operación
 */
public record AcabadoResponseDTO(
        Integer id,
        String familia,
        String nombre,
        String colorBase,
        String textura,
        String fabricante,
        String codFabricante
) {
}