package com.api.tresvetas.proyectos.service;

import com.api.tresvetas.proyectos.dto.patch.ProyectoPatchDTO;
import com.api.tresvetas.proyectos.dto.request.ProyectoRequestDTO;
import com.api.tresvetas.proyectos.dto.response.ProyectoResponseDTO;
import com.api.tresvetas.proyectos.dto.update.ProyectoUpdateDTO;
import java.util.List;

/**
 * Describe el servicio de aplicación ProyectoService del dominio proyectos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface ProyectoService {

    List<ProyectoResponseDTO> getAllProyectos();

    List<ProyectoResponseDTO> getProyectosByUsuario(String email);

    ProyectoResponseDTO getProyectoById(Integer id);

    ProyectoResponseDTO create(String email, ProyectoRequestDTO dto);

    ProyectoResponseDTO update(Integer id, ProyectoUpdateDTO dto);

    ProyectoResponseDTO patch(Integer id, ProyectoPatchDTO dto);

    void delete(Integer id);

    boolean isOwner(Integer id, String email);
}