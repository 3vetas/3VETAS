package com.api.tresvetas.pedidos.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.math.BigDecimal;

/**
 * Describe el DTO de respuesta LineaPedidoResponseDTO del dominio pedidos y su papel en la API.
 *
     * @param id valor incluido en la respuesta
     * @param optimizacionId valor incluido en la respuesta
     * @param importe valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
    "id",
    "optimizacionId",
    "importe"
})
/**
 * Ejecuta la operación LineaPedidoResponseDTO definida por este componente.
     * @param id parámetro de la operación
     * @param optimizacionId parámetro de la operación
     * @param importe parámetro de la operación
 */
public record LineaPedidoResponseDTO(
        Integer id,
        Integer optimizacionId,
        BigDecimal importe
) {

}