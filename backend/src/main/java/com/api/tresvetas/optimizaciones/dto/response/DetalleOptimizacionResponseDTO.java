package com.api.tresvetas.optimizaciones.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.math.BigDecimal;
import java.util.List;

/**
 * Describe el DTO de respuesta DetalleOptimizacionResponseDTO del dominio optimizaciones y su papel en la API.
 *
     * @param id valor incluido en la respuesta
     * @param tableroId valor incluido en la respuesta
     * @param cantidad valor incluido en la respuesta
     * @param precio valor incluido en la respuesta
     * @param unidades valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
    "id",
    "tableroId",
    "cantidad",
    "precio",
    "unidades"
})
/**
 * Ejecuta la operación DetalleOptimizacionResponseDTO definida por este componente.
     * @param id parámetro de la operación
     * @param tableroId parámetro de la operación
     * @param cantidad parámetro de la operación
     * @param precio parámetro de la operación
     * @param unidades parámetro de la operación
 */
public record DetalleOptimizacionResponseDTO(
        Integer id,
        Integer tableroId,
        Integer cantidad,
        BigDecimal precio,
        List<UnidadTableroOptimizacionResponseDTO> unidades
) {

}
