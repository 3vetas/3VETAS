package com.api.tresvetas.proyectos.controller;

import com.api.tresvetas.common.dto.ApiResponse;
import com.api.tresvetas.common.factory.ApiResponseFactory;
import com.api.tresvetas.proyectos.dto.patch.TableroProyectoPatchDTO;
import com.api.tresvetas.proyectos.dto.request.TableroProyectoRequestDTO;
import com.api.tresvetas.proyectos.dto.response.TableroProyectoResponseDTO;
import com.api.tresvetas.proyectos.dto.update.TableroProyectoUpdateDTO;
import com.api.tresvetas.proyectos.service.TableroProyectoService;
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
 * Describe el controlador REST TableroProyectoController del dominio proyectos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@RestController
@RequiredArgsConstructor
public class TableroProyectoController {

    private final TableroProyectoService tableroProyectoService;

    @GetMapping("/proyectos/{proyectoId}/tableros")
    @PreAuthorize("hasRole('ADMIN') or @proyectoServiceImpl.isOwner(#proyectoId, principal.subject)")
    /**
     * Ejecuta la operación getAllTablerosProyecto definida por este componente.
     * @param proyectoId parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<List<TableroProyectoResponseDTO>>> getAllTablerosProyecto(
            @PathVariable Integer proyectoId,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Tableros del proyecto obtenidos correctamente.",
                tableroProyectoService.getAllTablerosProyecto(proyectoId),
                request
        );
    }

    @GetMapping("/tableros-proyecto/{id}")
    @PreAuthorize("hasRole('ADMIN') or @tableroProyectoServiceImpl.isOwner(#id, principal.subject)")
    /**
     * Ejecuta la operación getTableroProyectoById definida por este componente.
     * @param id parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<TableroProyectoResponseDTO>> getTableroProyectoById(
            @PathVariable Integer id,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Tablero del proyecto obtenido correctamente.",
                tableroProyectoService.getTableroProyectoById(id),
                request
        );
    }

    @PostMapping("/proyectos/{proyectoId}/tableros")
    @PreAuthorize("@proyectoServiceImpl.isOwner(#proyectoId, principal.subject)")
    /**
     * Ejecuta la operación create definida por este componente.
     * @param proyectoId parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<TableroProyectoResponseDTO>> create(
            @PathVariable Integer proyectoId,
            @Valid @RequestBody TableroProyectoRequestDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.CREATED,
                "Tablero del proyecto creado correctamente.",
                tableroProyectoService.create(proyectoId, dto),
                request
        );
    }

    @PutMapping("/tableros-proyecto/{id}")
    @PreAuthorize("@tableroProyectoServiceImpl.isOwner(#id, principal.subject)")
    /**
     * Ejecuta la operación update definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<TableroProyectoResponseDTO>> update(
            @PathVariable Integer id,
            @Valid @RequestBody TableroProyectoUpdateDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Tablero del proyecto actualizado correctamente.",
                tableroProyectoService.update(id, dto),
                request
        );
    }

    @PatchMapping("/tableros-proyecto/{id}")
    @PreAuthorize("@tableroProyectoServiceImpl.isOwner(#id, principal.subject)")
    /**
     * Ejecuta la operación patch definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<TableroProyectoResponseDTO>> patch(
            @PathVariable Integer id,
            @Valid @RequestBody TableroProyectoPatchDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Tablero del proyecto actualizado correctamente.",
                tableroProyectoService.patch(id, dto),
                request
        );
    }

    @DeleteMapping("/tableros-proyecto/{id}")
    @PreAuthorize("@tableroProyectoServiceImpl.isOwner(#id, principal.subject)")
    /**
     * Ejecuta la operación delete definida por este componente.
     * @param id parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        tableroProyectoService.delete(id);

        return ResponseEntity.noContent().build();
    }
}