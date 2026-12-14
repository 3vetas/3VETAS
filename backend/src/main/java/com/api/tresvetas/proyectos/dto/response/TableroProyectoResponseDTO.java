package com.api.tresvetas.proyectos.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.util.List;


/**
 * Describe el DTO de respuesta TableroProyectoResponseDTO del dominio proyectos y su papel en la API.
 *
     * @param id valor incluido en la respuesta
     * @param tipoTableroId valor incluido en la respuesta
     * @param acabadoId valor incluido en la respuesta
     * @param grosorId valor incluido en la respuesta
     * @param piezas valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
    "id",
    "tipoTableroId",
    "acabadoId",
    "grosorId",
    "piezas"
})
/**
 * Ejecuta la operación TableroProyectoResponseDTO definida por este componente.
     * @param id parámetro de la operación
     * @param tipoTableroId parámetro de la operación
     * @param acabadoId parámetro de la operación
     * @param grosorId parámetro de la operación
     * @param piezas parámetro de la operación
 */
public record TableroProyectoResponseDTO(
        Integer id,
        Integer tipoTableroId,
        Integer acabadoId,
        Integer grosorId,
        List<PiezaResponseDTO> piezas
        ) {
}
