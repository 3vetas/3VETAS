package com.api.tresvetas.catalogo.service;

import com.api.tresvetas.catalogo.dto.patch.TableroPatchDTO;
import com.api.tresvetas.catalogo.dto.request.TableroRequestDTO;
import com.api.tresvetas.catalogo.dto.response.TableroResponseDTO;
import com.api.tresvetas.catalogo.dto.update.TableroUpdateDTO;
import com.api.tresvetas.catalogo.entity.Acabado;
import com.api.tresvetas.catalogo.entity.Formato;
import com.api.tresvetas.catalogo.entity.Grosor;
import com.api.tresvetas.catalogo.entity.Tablero;
import com.api.tresvetas.catalogo.entity.TipoTablero;
import com.api.tresvetas.catalogo.mapper.TableroMapper;
import com.api.tresvetas.catalogo.repository.AcabadoRepository;
import com.api.tresvetas.catalogo.repository.FormatoRepository;
import com.api.tresvetas.catalogo.repository.GrosorRepository;
import com.api.tresvetas.catalogo.repository.TableroRepository;
import com.api.tresvetas.catalogo.repository.TipoTableroRepository;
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
public class TableroServiceImpl implements TableroService {

    private final TableroRepository tableroRepository;
    private final TipoTableroRepository tipoTableroRepository;
    private final AcabadoRepository acabadoRepository;
    private final FormatoRepository formatoRepository;
    private final GrosorRepository grosorRepository;
    private final TableroMapper tableroMapper;

    @Override
    @Transactional(readOnly = true)
    public List<TableroResponseDTO> getAllTableros() {
        return tableroRepository.findAll()
                .stream()
                .map(tableroMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TableroResponseDTO getTableroById(Integer id) {
        return tableroMapper.toResponseDTO(findTableroById(id));
    }

    @Override
    @Transactional
    public TableroResponseDTO create(TableroRequestDTO dto) {
        Tablero tablero = tableroMapper.toEntity(dto);

        tablero.setTipoTablero(findTipoTableroById(dto.getTipoTableroId()));
        tablero.setAcabado(findAcabadoById(dto.getAcabadoId()));
        tablero.setFormato(findFormatoById(dto.getFormatoId()));
        tablero.setGrosor(findGrosorById(dto.getGrosorId()));

        return saveTablero(tablero);
    }

    @Override
    @Transactional
    public TableroResponseDTO update(Integer id, TableroUpdateDTO dto) {
        Tablero tablero = findTableroById(id);

        tableroMapper.updateEntity(dto, tablero);

        tablero.setTipoTablero(findTipoTableroById(dto.getTipoTableroId()));
        tablero.setAcabado(findAcabadoById(dto.getAcabadoId()));
        tablero.setFormato(findFormatoById(dto.getFormatoId()));
        tablero.setGrosor(findGrosorById(dto.getGrosorId()));

        return saveTablero(tablero);
    }

    @Override
    @Transactional
    public TableroResponseDTO patch(Integer id, TableroPatchDTO dto) {
        Tablero tablero = findTableroById(id);

        tableroMapper.patchEntity(dto, tablero);

        if (dto.getTipoTableroId() != null) {
            tablero.setTipoTablero(
                    findTipoTableroById(dto.getTipoTableroId())
            );
        }

        if (dto.getAcabadoId() != null) {
            tablero.setAcabado(
                    findAcabadoById(dto.getAcabadoId())
            );
        }

        if (dto.getFormatoId() != null) {
            tablero.setFormato(
                    findFormatoById(dto.getFormatoId())
            );
        }

        if (dto.getGrosorId() != null) {
            tablero.setGrosor(
                    findGrosorById(dto.getGrosorId())
            );
        }

        return saveTablero(tablero);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Tablero tablero = findTableroById(id);

        try {
            tableroRepository.delete(tablero);
            tableroRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(
                    "No se puede eliminar el tablero porque tiene registros asociados."
            );
        }
    }

    private TableroResponseDTO saveTablero(Tablero tablero) {
        try {
            return tableroMapper.toResponseDTO(
                    tableroRepository.saveAndFlush(tablero)
            );
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(
                    "No se puede guardar el tablero porque se incumple una restricción de integridad."
            );
        }
    }

    private Tablero findTableroById(Integer id) {
        return tableroRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado el tablero."
                ));
    }

    private TipoTablero findTipoTableroById(Integer id) {
        return tipoTableroRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado el tipo de tablero."
                ));
    }

    private Acabado findAcabadoById(Integer id) {
        return acabadoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado el acabado."
                ));
    }

    private Formato findFormatoById(Integer id) {
        return formatoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado el formato."
                ));
    }

    private Grosor findGrosorById(Integer id) {
        return grosorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado el grosor."
                ));
    }
}