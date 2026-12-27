package com.api.tresvetas.documentos.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.time.LocalDateTime;

/**
 * Describe el DTO de respuesta DocumentoResponseDTO del dominio documentos y su papel en la API.
 *
     * @param id valor incluido en la respuesta
     * @param optimizacionId valor incluido en la respuesta
     * @param pedidoId valor incluido en la respuesta
     * @param tipoDocumento valor incluido en la respuesta
     * @param nombreOriginal valor incluido en la respuesta
     * @param nombreFisico valor incluido en la respuesta
     * @param extension valor incluido en la respuesta
     * @param tamanoBytes valor incluido en la respuesta
     * @param rutaArchivo valor incluido en la respuesta
     * @param fechaGeneracion valor incluido en la respuesta
     * @param activo valor incluido en la respuesta
 * @author Jabier Zurro Aduriz
 */
@JsonPropertyOrder({
    "id",
    "optimizacionId",
    "pedidoId",
    "tipoDocumento",
    "nombreOriginal",
    "nombreFisico",
    "extension",
    "tamanoBytes",
    "rutaArchivo",
    "fechaGeneracion",
    "activo"
})
/**
 * Ejecuta la operación DocumentoResponseDTO definida por este componente.
     * @param id parámetro de la operación
     * @param optimizacionId parámetro de la operación
     * @param pedidoId parámetro de la operación
     * @param tipoDocumento parámetro de la operación
     * @param nombreOriginal parámetro de la operación
     * @param nombreFisico parámetro de la operación
     * @param extension parámetro de la operación
     * @param tamanoBytes parámetro de la operación
     * @param rutaArchivo parámetro de la operación
     * @param fechaGeneracion parámetro de la operación
     * @param activo parámetro de la operación
 */
public record DocumentoResponseDTO(
        Integer id,
        Integer optimizacionId,
        Integer pedidoId,
        String tipoDocumento,
        String nombreOriginal,
        String nombreFisico,
        String extension,
        Long tamanoBytes,
        String rutaArchivo,
        LocalDateTime fechaGeneracion,
        Boolean activo
) {

}
