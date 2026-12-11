package com.api.tresvetas.proyectos.service;

import com.api.tresvetas.proyectos.dto.patch.PiezaPatchDTO;
import com.api.tresvetas.proyectos.dto.request.PiezaRequestDTO;
import com.api.tresvetas.proyectos.dto.response.PiezaResponseDTO;
import com.api.tresvetas.proyectos.dto.update.PiezaUpdateDTO;
import java.util.List;

/**
 * Describe el servicio de aplicación PiezaService del dominio proyectos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface PiezaService {

    List<PiezaResponseDTO> getAllPiezas(Integer tableroProyectoId);

    PiezaResponseDTO getPiezaById(Integer id);

    PiezaResponseDTO create(Integer tableroProyectoId, PiezaRequestDTO dto);

    PiezaResponseDTO update(Integer id, PiezaUpdateDTO dto);

    PiezaResponseDTO patch(Integer id, PiezaPatchDTO dto);

    void delete(Integer id);

    boolean isOwner(Integer id, String email);
}