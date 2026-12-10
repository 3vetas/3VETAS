package com.api.tresvetas.optimizaciones.controller;

import com.api.tresvetas.common.dto.ApiResponse;
import com.api.tresvetas.common.factory.ApiResponseFactory;
import com.api.tresvetas.optimizaciones.dto.patch.OptimizacionPatchDTO;
import com.api.tresvetas.optimizaciones.dto.request.OptimizacionRequestDTO;
import com.api.tresvetas.optimizaciones.dto.response.OptimizacionResponseDTO;
import com.api.tresvetas.optimizaciones.service.OptimizacionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Describe el controlador REST OptimizacionController del dominio optimizaciones y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@RestController
@RequiredArgsConstructor
public class OptimizacionController {

    private final OptimizacionService optimizacionService;

    @GetMapping("/tableros-proyecto/{tableroProyectoId}/optimizaciones")
    @PreAuthorize("hasRole('ADMIN') or "
            + "@tableroProyectoServiceImpl.isOwner("
            + "#tableroProyectoId, principal.subject)")
    /**
     * Ejecuta la operación getAllOptimizaciones definida por este componente.
     * @param tableroProyectoId parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<List<OptimizacionResponseDTO>>>
            getAllOptimizaciones(
                    @PathVariable Integer tableroProyectoId,
                    HttpServletRequest request
            ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Optimizaciones obtenidas correctamente.",
                optimizacionService.getAllOptimizaciones(tableroProyectoId),
                request
        );
    }

    @GetMapping("/optimizaciones/{id}")
    @PreAuthorize("hasRole('ADMIN') or "
            + "@optimizacionServiceImpl.isOwner(#id, principal.subject)")
    /**
     * Ejecuta la operación getOptimizacionById definida por este componente.
     * @param id parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<OptimizacionResponseDTO>>
            getOptimizacionById(
                    @PathVariable Integer id,
                    HttpServletRequest request
            ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Optimización obtenida correctamente.",
                optimizacionService.getOptimizacionById(id),
                request
        );
    }

    @PostMapping("/optimizaciones")
    @PreAuthorize("@tableroProyectoServiceImpl.isOwner("
            + "#dto.tableroProyectoId, principal.subject)")
    /**
     * Ejecuta la operación create definida por este componente.
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<List<OptimizacionResponseDTO>>> create(
            @Valid @RequestBody OptimizacionRequestDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.CREATED,
                "Optimizaciones generadas correctamente.",
                optimizacionService.create(dto),
                request
        );
    }

    @PatchMapping("/optimizaciones/{id}")
    @PreAuthorize("@optimizacionServiceImpl.isOwner(#id, principal.subject)")
    /**
     * Ejecuta la operación patch definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<OptimizacionResponseDTO>> patch(
            @PathVariable Integer id,
            @Valid @RequestBody OptimizacionPatchDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Optimización actualizada correctamente.",
                optimizacionService.patch(id, dto),
                request
        );
    }

    @DeleteMapping("/optimizaciones/{id}")
    @PreAuthorize("@optimizacionServiceImpl.isOwner(#id, principal.subject)")
    /**
     * Ejecuta la operación delete definida por este componente.
     * @param id parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        optimizacionService.delete(id);

        return ResponseEntity.noContent().build();
    }
}