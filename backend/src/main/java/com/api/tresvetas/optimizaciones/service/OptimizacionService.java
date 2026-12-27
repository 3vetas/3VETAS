package com.api.tresvetas.optimizaciones.service;

import com.api.tresvetas.optimizaciones.dto.patch.OptimizacionPatchDTO;
import com.api.tresvetas.optimizaciones.dto.request.OptimizacionRequestDTO;
import com.api.tresvetas.optimizaciones.dto.response.OptimizacionResponseDTO;
import java.util.List;

/**
 * Describe el servicio de aplicación OptimizacionService del dominio optimizaciones y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface OptimizacionService {

    List<OptimizacionResponseDTO> getAllOptimizaciones(
            Integer tableroProyectoId
    );

    OptimizacionResponseDTO getOptimizacionById(Integer id);

    List<OptimizacionResponseDTO> create(OptimizacionRequestDTO dto);

    OptimizacionResponseDTO patch(
            Integer id,
            OptimizacionPatchDTO dto
    );

    void delete(Integer id);

    void invalidarOptimizaciones(Integer tableroProyectoId);

    boolean isOwner(Integer id, String email);
}