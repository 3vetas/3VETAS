package com.api.tresvetas.optimizaciones.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.math.BigDecimal;

/**
 * Describe el DTO de respuesta DistribucionPiezaResponseDTO del dominio optimizaciones y su papel en la API.
 *
     * @param id valor incluido en la respuesta
     * @param piezaId valor incluido en la respuesta
     * @param numeroUnidad valor incluido en la respuesta
     * @param ordenDibujo valor incluido en la respuesta
     * @param posicionXmm valor incluido en la respuesta
     * @param posicionYmm valor incluido en la respuesta
     * @param anchoFinalMm valor incluido en la respuesta
     * @param altoFinalMm valor incluido en la respuesta
     * @param rotada valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
    "id",
    "piezaId",
    "numeroUnidad",
    "ordenDibujo",
    "posicionXmm",
    "posicionYmm",
    "anchoFinalMm",
    "altoFinalMm",
    "rotada"
})
/**
 * Ejecuta la operación DistribucionPiezaResponseDTO definida por este componente.
     * @param id parámetro de la operación
     * @param piezaId parámetro de la operación
     * @param numeroUnidad parámetro de la operación
     * @param ordenDibujo parámetro de la operación
     * @param posicionXmm parámetro de la operación
     * @param posicionYmm parámetro de la operación
     * @param anchoFinalMm parámetro de la operación
     * @param altoFinalMm parámetro de la operación
     * @param rotada parámetro de la operación
 */
public record DistribucionPiezaResponseDTO(
        Integer id,
        Integer piezaId,
        Integer numeroUnidad,
        Integer ordenDibujo,
        BigDecimal posicionXmm,
        BigDecimal posicionYmm,
        BigDecimal anchoFinalMm,
        BigDecimal altoFinalMm,
        Boolean rotada
) {

}
