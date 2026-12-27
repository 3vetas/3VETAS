package com.api.tresvetas.common.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * Representa componente HealthResponseDTO del dominio common. Su comportamiento se define por sus operaciones y relaciones declaradas en esta clase.
 *
     * @param status valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({"status"})
/**
 * Ejecuta la operación HealthResponseDTO definida por este componente.
     * @param status parámetro de la operación
 */
public record HealthResponseDTO(
        String status
) {
}