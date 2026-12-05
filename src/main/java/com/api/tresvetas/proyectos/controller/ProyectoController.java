package com.api.tresvetas.proyectos.controller;

import com.api.tresvetas.common.dto.ApiResponse;
import com.api.tresvetas.common.factory.ApiResponseFactory;
import com.api.tresvetas.proyectos.dto.patch.ProyectoPatchDTO;
import com.api.tresvetas.proyectos.dto.request.ProyectoRequestDTO;
import com.api.tresvetas.proyectos.dto.response.ProyectoResponseDTO;
import com.api.tresvetas.proyectos.dto.update.ProyectoUpdateDTO;
import com.api.tresvetas.proyectos.service.ProyectoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author Jabier Zurro Aduriz
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/proyectos")
public class ProyectoController {

    private final ProyectoService proyectoService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<ProyectoResponseDTO>>> getAllProyectos(
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Proyectos obtenidos correctamente.",
                proyectoService.getAllProyectos(),
                request
        );
    }

    @GetMapping("/mis-proyectos")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ProyectoResponseDTO>>> getProyectosByUsuario(
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Proyectos del usuario obtenidos correctamente.",
                proyectoService.getProyectosByUsuario(jwt.getSubject()),
                request
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @proyectoServiceImpl.isOwner(#id, principal.subject)")
    public ResponseEntity<ApiResponse<ProyectoResponseDTO>> getProyectoById(
            @PathVariable Integer id,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Proyecto obtenido correctamente.",
                proyectoService.getProyectoById(id),
                request
        );
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ProyectoResponseDTO>> create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ProyectoRequestDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.CREATED,
                "Proyecto creado correctamente.",
                proyectoService.create(jwt.getSubject(), dto),
                request
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("@proyectoServiceImpl.isOwner(#id, principal.subject)")
    public ResponseEntity<ApiResponse<ProyectoResponseDTO>> update(
            @PathVariable Integer id,
            @Valid @RequestBody ProyectoUpdateDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Proyecto actualizado correctamente.",
                proyectoService.update(id, dto),
                request
        );
    }

    @PatchMapping("/{id}")
    @PreAuthorize("@proyectoServiceImpl.isOwner(#id, principal.subject)")
    public ResponseEntity<ApiResponse<ProyectoResponseDTO>> patch(
            @PathVariable Integer id,
            @Valid @RequestBody ProyectoPatchDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Proyecto actualizado correctamente.",
                proyectoService.patch(id, dto),
                request
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@proyectoServiceImpl.isOwner(#id, principal.subject)")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        proyectoService.delete(id);

        return ResponseEntity.noContent().build();
    }
}