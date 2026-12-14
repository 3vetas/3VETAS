package com.api.tresvetas.catalogo.service;

import com.api.tresvetas.catalogo.dto.patch.TipoTableroPatchDTO;
import com.api.tresvetas.catalogo.dto.request.TipoTableroRequestDTO;
import com.api.tresvetas.catalogo.dto.response.TipoTableroResponseDTO;
import com.api.tresvetas.catalogo.dto.update.TipoTableroUpdateDTO;
import com.api.tresvetas.catalogo.entity.TipoTablero;
import com.api.tresvetas.catalogo.mapper.TipoTableroMapper;
import com.api.tresvetas.catalogo.repository.TipoTableroRepository;
import com.api.tresvetas.common.exception.base.ConflictException;
import com.api.tresvetas.common.exception.base.NotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Describe el servicio de aplicación TipoTableroServiceImpl del dominio catalogo y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Service
@RequiredArgsConstructor
public class TipoTableroServiceImpl implements TipoTableroService {

    private final TipoTableroRepository tipoTableroRepository;
    private final TipoTableroMapper tipoTableroMapper;

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getAllTiposTablero definida por este componente.
     */
    public List<TipoTableroResponseDTO> getAllTiposTablero() {
        return tipoTableroRepository.findAll()
                .stream()
                .map(tipoTableroMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getTipoTableroById definida por este componente.
     * @param id parámetro de la operación
     */
    public TipoTableroResponseDTO getTipoTableroById(Integer id) {
        return tipoTableroMapper.toResponseDTO(findTipoTableroById(id));
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación create definida por este componente.
     * @param dto parámetro de la operación
     */
    public TipoTableroResponseDTO create(TipoTableroRequestDTO dto) {
        TipoTablero tipoTablero = tipoTableroMapper.toEntity(dto);

        return tipoTableroMapper.toResponseDTO(
                tipoTableroRepository.save(tipoTablero)
        );
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación update definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     */
    public TipoTableroResponseDTO update(Integer id, TipoTableroUpdateDTO dto) {
        TipoTablero tipoTablero = findTipoTableroById(id);

        tipoTableroMapper.updateEntity(dto, tipoTablero);

        return tipoTableroMapper.toResponseDTO(
                tipoTableroRepository.save(tipoTablero)
        );
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación patch definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     */
    public TipoTableroResponseDTO patch(Integer id, TipoTableroPatchDTO dto) {
        TipoTablero tipoTablero = findTipoTableroById(id);

        tipoTableroMapper.patchEntity(dto, tipoTablero);

        return tipoTableroMapper.toResponseDTO(
                tipoTableroRepository.save(tipoTablero)
        );
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación delete definida por este componente.
     * @param id parámetro de la operación
     */
    public void delete(Integer id) {
        TipoTablero tipoTablero = findTipoTableroById(id);

        try {
            tipoTableroRepository.delete(tipoTablero);
            tipoTableroRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(
                    "No se puede eliminar el tipo de tablero porque tiene registros asociados."
            );
        }
    }

    private TipoTablero findTipoTableroById(Integer id) {
        return tipoTableroRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado el tipo de tablero."
                ));
    }
}