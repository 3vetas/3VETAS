package com.api.tresvetas.common.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({"status"})
public record HealthResponseDTO(
        String status
) {
}