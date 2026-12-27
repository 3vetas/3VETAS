package com.api.tresvetas.catalogo.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.math.BigDecimal;

/**
 * Describe el DTO de respuesta GrosorResponseDTO del dominio catalogo y su papel en la API.
 *
     * @param id valor incluido en la respuesta
     * @param espesorMm valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({"id", "espesorMm"})
/**
 * Ejecuta la operación GrosorResponseDTO definida por este componente.
     * @param id parámetro de la operación
     * @param espesorMm parámetro de la operación
 */
public record GrosorResponseDTO(
        Integer id,
        BigDecimal espesorMm
) {
}