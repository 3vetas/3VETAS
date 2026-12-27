package com.api.tresvetas.catalogo.service;

import com.api.tresvetas.catalogo.dto.patch.GrosorPatchDTO;
import com.api.tresvetas.catalogo.dto.request.GrosorRequestDTO;
import com.api.tresvetas.catalogo.dto.response.GrosorResponseDTO;
import com.api.tresvetas.catalogo.dto.update.GrosorUpdateDTO;
import com.api.tresvetas.catalogo.entity.Grosor;
import com.api.tresvetas.catalogo.mapper.GrosorMapper;
import com.api.tresvetas.catalogo.repository.GrosorRepository;
import com.api.tresvetas.common.exception.base.ConflictException;
import com.api.tresvetas.common.exception.base.NotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Describe el servicio de aplicación GrosorServiceImpl del dominio catalogo y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Service
@RequiredArgsConstructor
public class GrosorServiceImpl implements GrosorService {

    private final GrosorRepository grosorRepository;
    private final GrosorMapper grosorMapper;

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getAllGrosores definida por este componente.
     */
    public List<GrosorResponseDTO> getAllGrosores() {
        return grosorRepository.findAll()
                .stream()
                .map(grosorMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getGrosorById definida por este componente.
     * @param id parámetro de la operación
     */
    public GrosorResponseDTO getGrosorById(Integer id) {
        return grosorMapper.toResponseDTO(findGrosorById(id));
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación create definida por este componente.
     * @param dto parámetro de la operación
     */
    public GrosorResponseDTO create(GrosorRequestDTO dto) {
        Grosor grosor = grosorMapper.toEntity(dto);

        return grosorMapper.toResponseDTO(
                grosorRepository.save(grosor)
        );
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación update definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     */
    public GrosorResponseDTO update(Integer id, GrosorUpdateDTO dto) {
        Grosor grosor = findGrosorById(id);

        grosorMapper.updateEntity(dto, grosor);

        return grosorMapper.toResponseDTO(
                grosorRepository.save(grosor)
        );
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación patch definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     */
    public GrosorResponseDTO patch(Integer id, GrosorPatchDTO dto) {
        Grosor grosor = findGrosorById(id);

        grosorMapper.patchEntity(dto, grosor);

        return grosorMapper.toResponseDTO(
                grosorRepository.save(grosor)
        );
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación delete definida por este componente.
     * @param id parámetro de la operación
     */
    public void delete(Integer id) {
        Grosor grosor = findGrosorById(id);

        try {
            grosorRepository.delete(grosor);
            grosorRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(
                    "No se puede eliminar el grosor porque tiene registros asociados."
            );
        }
    }

    private Grosor findGrosorById(Integer id) {
        return grosorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado el grosor."
                ));
    }
}