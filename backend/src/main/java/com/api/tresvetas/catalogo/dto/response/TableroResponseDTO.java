package com.api.tresvetas.catalogo.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.math.BigDecimal;

/**
 * Describe el DTO de respuesta TableroResponseDTO del dominio catalogo y su papel en la API.
 *
     * @param id valor incluido en la respuesta
     * @param tipoTableroId valor incluido en la respuesta
     * @param acabadoId valor incluido en la respuesta
     * @param formatoId valor incluido en la respuesta
     * @param grosorId valor incluido en la respuesta
     * @param referencia valor incluido en la respuesta
     * @param descripcion valor incluido en la respuesta
     * @param precioTablero valor incluido en la respuesta
     * @param stockActual valor incluido en la respuesta
     * @param activo valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
    "id",
    "tipoTableroId",
    "acabadoId",
    "formatoId",
    "grosorId",
    "referencia",
    "descripcion",
    "precioTablero",
    "stockActual",
    "activo"
})
/**
 * Ejecuta la operación TableroResponseDTO definida por este componente.
     * @param id parámetro de la operación
     * @param tipoTableroId parámetro de la operación
     * @param acabadoId parámetro de la operación
     * @param formatoId parámetro de la operación
     * @param grosorId parámetro de la operación
     * @param referencia parámetro de la operación
     * @param descripcion parámetro de la operación
     * @param precioTablero parámetro de la operación
     * @param stockActual parámetro de la operación
     * @param activo parámetro de la operación
 */
public record TableroResponseDTO(
        Integer id,
        Integer tipoTableroId,
        Integer acabadoId,
        Integer formatoId,
        Integer grosorId,
        String referencia,
        String descripcion,
        BigDecimal precioTablero,
        Integer stockActual,
        Boolean activo
) {
}