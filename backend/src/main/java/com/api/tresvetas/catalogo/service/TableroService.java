package com.api.tresvetas.catalogo.service;

import com.api.tresvetas.catalogo.dto.patch.TableroPatchDTO;
import com.api.tresvetas.catalogo.dto.request.TableroRequestDTO;
import com.api.tresvetas.catalogo.dto.response.TableroResponseDTO;
import com.api.tresvetas.catalogo.dto.update.TableroUpdateDTO;
import java.util.List;

/**
 * Describe el servicio de aplicación TableroService del dominio catalogo y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface TableroService {

    List<TableroResponseDTO> getAllTableros();

    TableroResponseDTO getTableroById(Integer id);

    TableroResponseDTO create(TableroRequestDTO dto);

    TableroResponseDTO update(Integer id, TableroUpdateDTO dto);

    TableroResponseDTO patch(Integer id, TableroPatchDTO dto);

    void delete(Integer id);
}