package com.api.tresvetas.catalogo.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.math.BigDecimal;

/**
 * Describe el DTO de respuesta FormatoResponseDTO del dominio catalogo y su papel en la API.
 *
     * @param id valor incluido en la respuesta
     * @param anchoMm valor incluido en la respuesta
     * @param altoMm valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
    "id",
    "anchoMm",
    "altoMm"
})
/**
 * Ejecuta la operación FormatoResponseDTO definida por este componente.
     * @param id parámetro de la operación
     * @param anchoMm parámetro de la operación
     * @param altoMm parámetro de la operación
 */
public record FormatoResponseDTO(
        Integer id,
        BigDecimal anchoMm,
        BigDecimal altoMm
) {
}