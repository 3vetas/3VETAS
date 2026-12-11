package com.api.tresvetas.proyectos.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.math.BigDecimal;


/**
 * Describe el DTO de respuesta PiezaResponseDTO del dominio proyectos y su papel en la API.
 *
     * @param id valor incluido en la respuesta
     * @param descripcion valor incluido en la respuesta
     * @param anchoMm valor incluido en la respuesta
     * @param altoMm valor incluido en la respuesta
     * @param cantidad valor incluido en la respuesta
     * @param rotacionPermitida valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
    "id",
    "descripcion",
    "anchoMm",
    "altoMm",
    "cantidad",
    "rotacionPermitida"
})
/**
 * Ejecuta la operación PiezaResponseDTO definida por este componente.
     * @param id parámetro de la operación
     * @param descripcion parámetro de la operación
     * @param anchoMm parámetro de la operación
     * @param altoMm parámetro de la operación
     * @param cantidad parámetro de la operación
     * @param rotacionPermitida parámetro de la operación
 */
public record PiezaResponseDTO(
        Integer id,
        String descripcion,
        BigDecimal anchoMm,
        BigDecimal altoMm,
        Integer cantidad,
        Boolean rotacionPermitida
        ) {
}
