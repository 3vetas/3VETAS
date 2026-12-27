package com.api.tresvetas.pedidos.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Describe el DTO de respuesta PedidoResponseDTO del dominio pedidos y su papel en la API.
 *
     * @param id valor incluido en la respuesta
     * @param personaId valor incluido en la respuesta
     * @param proyectoId valor incluido en la respuesta
     * @param direccionEnvioId valor incluido en la respuesta
     * @param direccionFacturacionId valor incluido en la respuesta
     * @param estado valor incluido en la respuesta
     * @param costeCorte valor incluido en la respuesta
     * @param baseImponible valor incluido en la respuesta
     * @param descuento valor incluido en la respuesta
     * @param importeIva valor incluido en la respuesta
     * @param importeFinal valor incluido en la respuesta
     * @param fechaPedido valor incluido en la respuesta
     * @param fechaActualizacion valor incluido en la respuesta
     * @param lineas valor incluido en la respuesta
     * @param historialEstados valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
    "id",
    "personaId",
    "proyectoId",
    "direccionEnvioId",
    "direccionFacturacionId",
    "estado",
    "costeCorte",
    "baseImponible",
    "descuento",
    "importeIva",
    "importeFinal",
    "fechaPedido",
    "fechaActualizacion",
    "lineas",
    "historialEstados"
})
/**
 * Ejecuta la operación PedidoResponseDTO definida por este componente.
     * @param id parámetro de la operación
     * @param personaId parámetro de la operación
     * @param proyectoId parámetro de la operación
     * @param direccionEnvioId parámetro de la operación
     * @param direccionFacturacionId parámetro de la operación
     * @param estado parámetro de la operación
     * @param costeCorte parámetro de la operación
     * @param baseImponible parámetro de la operación
     * @param descuento parámetro de la operación
     * @param importeIva parámetro de la operación
     * @param importeFinal parámetro de la operación
     * @param fechaPedido parámetro de la operación
     * @param fechaActualizacion parámetro de la operación
     * @param lineas parámetro de la operación
     * @param historialEstados parámetro de la operación
 */
public record PedidoResponseDTO(
        Integer id,
        Integer personaId,
        Integer proyectoId,
        Integer direccionEnvioId,
        Integer direccionFacturacionId,
        String estado,
        BigDecimal costeCorte,
        BigDecimal baseImponible,
        BigDecimal descuento,
        BigDecimal importeIva,
        BigDecimal importeFinal,
        LocalDateTime fechaPedido,
        LocalDateTime fechaActualizacion,
        List<LineaPedidoResponseDTO> lineas,
        List<PedidoEstadoResponseDTO> historialEstados
) {

}