package com.api.tresvetas.usuarios.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * 
 *
     * @param id valor incluido en la respuesta
     * @param email valor incluido en la respuesta
     * @param rol valor incluido en la respuesta
     * @param activo valor incluido en la respuesta
     * @param persona valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
        "id",
        "email",
        "rol",
        "activo",
        "persona"
})
/**
 * Ejecuta la operación UsuarioResponseDTO definida por este componente.
     * @param id parámetro de la operación
     * @param email parámetro de la operación
     * @param rol parámetro de la operación
     * @param activo parámetro de la operación
     * @param persona parámetro de la operación
 */
public record UsuarioResponseDTO(
        Integer id,
        String email,
        RolResponseDTO rol,
        Boolean activo,
        PersonaResponseDTO persona
) {
}