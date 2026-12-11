package com.api.tresvetas.proyectos.service;

import com.api.tresvetas.proyectos.dto.patch.TableroProyectoPatchDTO;
import com.api.tresvetas.proyectos.dto.request.TableroProyectoRequestDTO;
import com.api.tresvetas.proyectos.dto.response.TableroProyectoResponseDTO;
import com.api.tresvetas.proyectos.dto.update.TableroProyectoUpdateDTO;
import java.util.List;

/**
 * Describe el servicio de aplicación TableroProyectoService del dominio proyectos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface TableroProyectoService {

    List<TableroProyectoResponseDTO> getAllTablerosProyecto(Integer proyectoId);

    TableroProyectoResponseDTO getTableroProyectoById(Integer id);

    TableroProyectoResponseDTO create(Integer proyectoId, TableroProyectoRequestDTO dto);

    TableroProyectoResponseDTO update(Integer id, TableroProyectoUpdateDTO dto);

    TableroProyectoResponseDTO patch(Integer id, TableroProyectoPatchDTO dto);

    void delete(Integer id);

    boolean isOwner(Integer id, String email);
}