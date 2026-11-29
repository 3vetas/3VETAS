package com.api.tresvetas.common.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
    "service",
    "version",
    "description",
    "author"
})
public record ApiInfoResponseDTO(
        String service,
        String version,
        String description,
        String author
) {
}