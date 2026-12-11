package com.api.tresvetas.pedidos.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.time.LocalDateTime;

/**
 * Describe el DTO de respuesta PedidoEstadoResponseDTO del dominio pedidos y su papel en la API.
 *
     * @param id valor incluido en la respuesta
     * @param estado valor incluido en la respuesta
     * @param comentario valor incluido en la respuesta
     * @param usuarioId valor incluido en la respuesta
     * @param fechaEstado valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
    "id",
    "estado",
    "comentario",
    "usuarioId",
    "fechaEstado"
})
/**
 * Ejecuta la operación PedidoEstadoResponseDTO definida por este componente.
     * @param id parámetro de la operación
     * @param estado parámetro de la operación
     * @param comentario parámetro de la operación
     * @param usuarioId parámetro de la operación
     * @param fechaEstado parámetro de la operación
 */
public record PedidoEstadoResponseDTO(
        Integer id,
        String estado,
        String comentario,
        Integer usuarioId,
        LocalDateTime fechaEstado
) {

}