package com.api.tresvetas.catalogo.service;

import com.api.tresvetas.catalogo.dto.patch.TipoTableroPatchDTO;
import com.api.tresvetas.catalogo.dto.request.TipoTableroRequestDTO;
import com.api.tresvetas.catalogo.dto.response.TipoTableroResponseDTO;
import com.api.tresvetas.catalogo.dto.update.TipoTableroUpdateDTO;
import java.util.List;

/**
 * Describe el servicio de aplicación TipoTableroService del dominio catalogo y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface TipoTableroService {

    List<TipoTableroResponseDTO> getAllTiposTablero();

    TipoTableroResponseDTO getTipoTableroById(Integer id);

    TipoTableroResponseDTO create(TipoTableroRequestDTO dto);

    TipoTableroResponseDTO update(Integer id, TipoTableroUpdateDTO dto);

    TipoTableroResponseDTO patch(Integer id, TipoTableroPatchDTO dto);

    void delete(Integer id);

}