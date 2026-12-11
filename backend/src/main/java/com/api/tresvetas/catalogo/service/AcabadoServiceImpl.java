package com.api.tresvetas.catalogo.service;

import com.api.tresvetas.catalogo.dto.patch.AcabadoPatchDTO;
import com.api.tresvetas.catalogo.dto.request.AcabadoRequestDTO;
import com.api.tresvetas.catalogo.dto.response.AcabadoResponseDTO;
import com.api.tresvetas.catalogo.dto.update.AcabadoUpdateDTO;
import com.api.tresvetas.catalogo.entity.Acabado;
import com.api.tresvetas.catalogo.mapper.AcabadoMapper;
import com.api.tresvetas.catalogo.repository.AcabadoRepository;
import com.api.tresvetas.common.exception.base.ConflictException;
import com.api.tresvetas.common.exception.base.NotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Describe el servicio de aplicación AcabadoServiceImpl del dominio catalogo y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Service
@RequiredArgsConstructor
public class AcabadoServiceImpl implements AcabadoService {

    private final AcabadoRepository acabadoRepository;
    private final AcabadoMapper acabadoMapper;

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getAllAcabados definida por este componente.
     */
    public List<AcabadoResponseDTO> getAllAcabados() {
        return acabadoRepository.findAll()
                .stream()
                .map(acabadoMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getAcabadoById definida por este componente.
     * @param id parámetro de la operación
     */
    public AcabadoResponseDTO getAcabadoById(Integer id) {
        return acabadoMapper.toResponseDTO(findAcabadoById(id));
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación create definida por este componente.
     * @param dto parámetro de la operación
     */
    public AcabadoResponseDTO create(AcabadoRequestDTO dto) {
        Acabado acabado = acabadoMapper.toEntity(dto);

        return acabadoMapper.toResponseDTO(
                acabadoRepository.save(acabado)
        );
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación update definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     */
    public AcabadoResponseDTO update(Integer id, AcabadoUpdateDTO dto) {
        Acabado acabado = findAcabadoById(id);

        acabadoMapper.updateEntity(dto, acabado);

        return acabadoMapper.toResponseDTO(
                acabadoRepository.save(acabado)
        );
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación patch definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     */
    public AcabadoResponseDTO patch(Integer id, AcabadoPatchDTO dto) {
        Acabado acabado = findAcabadoById(id);

        acabadoMapper.patchEntity(dto, acabado);

        return acabadoMapper.toResponseDTO(
                acabadoRepository.save(acabado)
        );
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación delete definida por este componente.
     * @param id parámetro de la operación
     */
    public void delete(Integer id) {
        Acabado acabado = findAcabadoById(id);

        try {
            acabadoRepository.delete(acabado);
            acabadoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(
                    "No se puede eliminar el acabado porque tiene registros asociados."
            );
        }
    }

    private Acabado findAcabadoById(Integer id) {
        return acabadoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado el acabado."
                ));
    }
}