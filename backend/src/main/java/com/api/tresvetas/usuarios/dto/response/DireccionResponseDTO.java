package com.api.tresvetas.usuarios.dto.response;

import com.api.tresvetas.usuarios.entity.TipoDireccion;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * Representa DTO de respuesta DireccionResponseDTO del dominio usuarios. Su comportamiento se define por sus operaciones y relaciones declaradas en esta clase.
 *
     * @param id valor incluido en la respuesta
     * @param tipo valor incluido en la respuesta
     * @param direccion valor incluido en la respuesta
     * @param cp valor incluido en la respuesta
     * @param municipio valor incluido en la respuesta
     * @param provincia valor incluido en la respuesta
     * @param pais valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
        "id",
        "tipo",
        "direccion",
        "cp",
        "municipio",
        "provincia",
        "pais"
})
/**
 * Ejecuta la operación DireccionResponseDTO definida por este componente.
     * @param id parámetro de la operación
     * @param tipo parámetro de la operación
     * @param direccion parámetro de la operación
     * @param cp parámetro de la operación
     * @param municipio parámetro de la operación
     * @param provincia parámetro de la operación
     * @param pais parámetro de la operación
 */
public record DireccionResponseDTO(
        Integer id,
        TipoDireccion tipo,
        String direccion,
        String cp,
        String municipio,
        String provincia,
        String pais
) {
}
