package com.api.tresvetas.usuarios.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * 
 *
     * @param requiereVerificacion valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
        "requiereVerificacion"
})
/**
 * Ejecuta la operación LoginResponseDTO definida por este componente.
     * @param requiereVerificacion parámetro de la operación
 */
public record LoginResponseDTO(
        Boolean requiereVerificacion
) {
}