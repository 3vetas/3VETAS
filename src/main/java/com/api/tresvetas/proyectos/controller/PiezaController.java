package com.api.tresvetas.proyectos.controller;

import com.api.tresvetas.common.dto.ApiResponse;
import com.api.tresvetas.common.factory.ApiResponseFactory;
import com.api.tresvetas.proyectos.dto.patch.PiezaPatchDTO;
import com.api.tresvetas.proyectos.dto.request.PiezaRequestDTO;
import com.api.tresvetas.proyectos.dto.response.PiezaResponseDTO;
import com.api.tresvetas.proyectos.dto.update.PiezaUpdateDTO;
import com.api.tresvetas.proyectos.service.PiezaService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Describe el controlador REST PiezaController del dominio proyectos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@RestController
@RequiredArgsConstructor
public class PiezaController {

    private final PiezaService piezaService;

    @GetMapping("/tableros-proyecto/{tableroProyectoId}/piezas")
    @PreAuthorize("hasRole('ADMIN') or @tableroProyectoServiceImpl.isOwner(#tableroProyectoId, principal.subject)")
    /**
     * Ejecuta la operación getAllPiezas definida por este componente.
     * @param tableroProyectoId parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<List<PiezaResponseDTO>>> getAllPiezas(
            @PathVariable Integer tableroProyectoId,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Piezas obtenidas correctamente.",
                piezaService.getAllPiezas(tableroProyectoId),
                request
        );
    }

    @GetMapping("/piezas/{id}")
    @PreAuthorize("hasRole('ADMIN') or @piezaServiceImpl.isOwner(#id, principal.subject)")
    /**
     * Ejecuta la operación getPiezaById definida por este componente.
     * @param id parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<PiezaResponseDTO>> getPiezaById(
            @PathVariable Integer id,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Pieza obtenida correctamente.",
                piezaService.getPiezaById(id),
                request
        );
    }

    @PostMapping("/tableros-proyecto/{tableroProyectoId}/piezas")
    @PreAuthorize("@tableroProyectoServiceImpl.isOwner(#tableroProyectoId, principal.subject)")
    /**
     * Ejecuta la operación create definida por este componente.
     * @param tableroProyectoId parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<PiezaResponseDTO>> create(
            @PathVariable Integer tableroProyectoId,
            @Valid @RequestBody PiezaRequestDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.CREATED,
                "Pieza creada correctamente.",
                piezaService.create(tableroProyectoId, dto),
                request
        );
    }

    @PutMapping("/piezas/{id}")
    @PreAuthorize("@piezaServiceImpl.isOwner(#id, principal.subject)")
    /**
     * Ejecuta la operación update definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<PiezaResponseDTO>> update(
            @PathVariable Integer id,
            @Valid @RequestBody PiezaUpdateDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Pieza actualizada correctamente.",
                piezaService.update(id, dto),
                request
        );
    }

    @PatchMapping("/piezas/{id}")
    @PreAuthorize("@piezaServiceImpl.isOwner(#id, principal.subject)")
    /**
     * Ejecuta la operación patch definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<PiezaResponseDTO>> patch(
            @PathVariable Integer id,
            @Valid @RequestBody PiezaPatchDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Pieza actualizada correctamente.",
                piezaService.patch(id, dto),
                request
        );
    }

    @DeleteMapping("/piezas/{id}")
    @PreAuthorize("@piezaServiceImpl.isOwner(#id, principal.subject)")
    /**
     * Ejecuta la operación delete definida por este componente.
     * @param id parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        piezaService.delete(id);

        return ResponseEntity.noContent().build();
    }
}