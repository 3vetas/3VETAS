package com.api.tresvetas.optimizaciones.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Describe el DTO de respuesta OptimizacionResponseDTO del dominio optimizaciones y su papel en la API.
 *
     * @param id valor incluido en la respuesta
     * @param tableroProyectoId valor incluido en la respuesta
     * @param nombreOpcion valor incluido en la respuesta
     * @param superficieUtilizada valor incluido en la respuesta
     * @param superficieDesperdiciada valor incluido en la respuesta
     * @param porcentajeAprovechamiento valor incluido en la respuesta
     * @param costeEstimado valor incluido en la respuesta
     * @param seleccionada valor incluido en la respuesta
     * @param fechaCalculo valor incluido en la respuesta
     * @param detalles valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
    "id",
    "tableroProyectoId",
    "nombreOpcion",
    "superficieUtilizada",
    "superficieDesperdiciada",
    "porcentajeAprovechamiento",
    "costeEstimado",
    "seleccionada",
    "fechaCalculo",
    "detalles"
})
/**
 * Ejecuta la operación OptimizacionResponseDTO definida por este componente.
     * @param id parámetro de la operación
     * @param tableroProyectoId parámetro de la operación
     * @param nombreOpcion parámetro de la operación
     * @param superficieUtilizada parámetro de la operación
     * @param superficieDesperdiciada parámetro de la operación
     * @param porcentajeAprovechamiento parámetro de la operación
     * @param costeEstimado parámetro de la operación
     * @param seleccionada parámetro de la operación
     * @param fechaCalculo parámetro de la operación
     * @param detalles parámetro de la operación
 */
public record OptimizacionResponseDTO(
        Integer id,
        Integer tableroProyectoId,
        String nombreOpcion,
        BigDecimal superficieUtilizada,
        BigDecimal superficieDesperdiciada,
        BigDecimal porcentajeAprovechamiento,
        BigDecimal costeEstimado,
        Boolean seleccionada,
        LocalDateTime fechaCalculo,
        List<DetalleOptimizacionResponseDTO> detalles
) {

}
