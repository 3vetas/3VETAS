package com.api.tresvetas.catalogo.service;

import com.api.tresvetas.catalogo.dto.patch.FormatoPatchDTO;
import com.api.tresvetas.catalogo.dto.request.FormatoRequestDTO;
import com.api.tresvetas.catalogo.dto.response.FormatoResponseDTO;
import com.api.tresvetas.catalogo.dto.update.FormatoUpdateDTO;
import com.api.tresvetas.catalogo.entity.Formato;
import com.api.tresvetas.catalogo.mapper.FormatoMapper;
import com.api.tresvetas.catalogo.repository.FormatoRepository;
import com.api.tresvetas.common.exception.base.ConflictException;
import com.api.tresvetas.common.exception.base.NotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author Jabier Zurro Aduriz
 */
@Service
@RequiredArgsConstructor
public class FormatoServiceImpl implements FormatoService {

    private final FormatoRepository formatoRepository;
    private final FormatoMapper formatoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<FormatoResponseDTO> getAllFormatos() {
        return formatoRepository.findAll()
                .stream()
                .map(formatoMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public FormatoResponseDTO getFormatoById(Integer id) {
        return formatoMapper.toResponseDTO(findFormatoById(id));
    }

    @Override
    @Transactional
    public FormatoResponseDTO create(FormatoRequestDTO dto) {
        Formato formato = formatoMapper.toEntity(dto);

        return formatoMapper.toResponseDTO(
                formatoRepository.save(formato)
        );
    }

    @Override
    @Transactional
    public FormatoResponseDTO update(Integer id, FormatoUpdateDTO dto) {
        Formato formato = findFormatoById(id);

        formatoMapper.updateEntity(dto, formato);

        return formatoMapper.toResponseDTO(
                formatoRepository.save(formato)
        );
    }

    @Override
    @Transactional
    public FormatoResponseDTO patch(Integer id, FormatoPatchDTO dto) {
        Formato formato = findFormatoById(id);

        formatoMapper.patchEntity(dto, formato);

        return formatoMapper.toResponseDTO(
                formatoRepository.save(formato)
        );
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Formato formato = findFormatoById(id);

        try {
            formatoRepository.delete(formato);
            formatoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(
                    "No se puede eliminar el formato porque tiene registros asociados."
            );
        }
    }

    private Formato findFormatoById(Integer id) {
        return formatoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado el formato."
                ));
    }
}