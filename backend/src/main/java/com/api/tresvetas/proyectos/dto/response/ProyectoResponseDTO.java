package com.api.tresvetas.proyectos.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.time.LocalDateTime;
import java.util.List;


/**
 * Describe el DTO de respuesta ProyectoResponseDTO del dominio proyectos y su papel en la API.
 *
     * @param id valor incluido en la respuesta
     * @param usuarioId valor incluido en la respuesta
     * @param nombre valor incluido en la respuesta
     * @param descripcion valor incluido en la respuesta
     * @param estado valor incluido en la respuesta
     * @param fechaCreacion valor incluido en la respuesta
     * @param fechaModificacion valor incluido en la respuesta
     * @param tableros valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
    "id",
    "usuarioId",
    "nombre",
    "descripcion",
    "estado",
    "fechaCreacion",
    "fechaModificacion",
    "tableros"
})
/**
 * Ejecuta la operación ProyectoResponseDTO definida por este componente.
     * @param id parámetro de la operación
     * @param usuarioId parámetro de la operación
     * @param nombre parámetro de la operación
     * @param descripcion parámetro de la operación
     * @param estado parámetro de la operación
     * @param fechaCreacion parámetro de la operación
     * @param fechaModificacion parámetro de la operación
     * @param tableros parámetro de la operación
 */
public record ProyectoResponseDTO(
        Integer id,
        Integer usuarioId,
        String nombre,
        String descripcion,
        String estado,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaModificacion,
        List<TableroProyectoResponseDTO> tableros
        ) {
}
