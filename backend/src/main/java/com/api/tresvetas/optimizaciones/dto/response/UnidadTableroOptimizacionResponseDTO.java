package com.api.tresvetas.optimizaciones.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.util.List;

/**
 * Describe el DTO de respuesta UnidadTableroOptimizacionResponseDTO del dominio optimizaciones y su papel en la API.
 *
     * @param id valor incluido en la respuesta
     * @param numeroTablero valor incluido en la respuesta
     * @param distribuciones valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
    "id",
    "numeroTablero",
    "distribuciones"
})
/**
 * Ejecuta la operación UnidadTableroOptimizacionResponseDTO definida por este componente.
     * @param id parámetro de la operación
     * @param numeroTablero parámetro de la operación
     * @param distribuciones parámetro de la operación
 */
public record UnidadTableroOptimizacionResponseDTO(
        Integer id,
        Integer numeroTablero,
        List<DistribucionPiezaResponseDTO> distribuciones
) {

}
