package com.api.tresvetas.common.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * Describe el componente ApiResponse del dominio common y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({"metadata", "message", "data"})
public record ApiResponse<T>(
        ApiMetadata metadata,
        String message,
        T data
) {
}