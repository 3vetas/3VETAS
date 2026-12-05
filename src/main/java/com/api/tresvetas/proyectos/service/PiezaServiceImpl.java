package com.api.tresvetas.proyectos.service;

import com.api.tresvetas.catalogo.entity.Formato;
import com.api.tresvetas.catalogo.repository.TableroRepository;
import com.api.tresvetas.common.exception.base.ConflictException;
import com.api.tresvetas.common.exception.base.NotFoundException;
import com.api.tresvetas.proyectos.dto.patch.PiezaPatchDTO;
import com.api.tresvetas.proyectos.dto.request.PiezaRequestDTO;
import com.api.tresvetas.proyectos.dto.response.PiezaResponseDTO;
import com.api.tresvetas.proyectos.dto.update.PiezaUpdateDTO;
import com.api.tresvetas.proyectos.entity.Pieza;
import com.api.tresvetas.proyectos.entity.TableroProyecto;
import com.api.tresvetas.proyectos.mapper.PiezaMapper;
import com.api.tresvetas.proyectos.repository.PiezaRepository;
import com.api.tresvetas.proyectos.repository.TableroProyectoRepository;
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
public class PiezaServiceImpl implements PiezaService {

    private final PiezaRepository piezaRepository;
    private final TableroProyectoRepository tableroProyectoRepository;
    private final TableroRepository tableroRepository;
    private final PiezaMapper piezaMapper;

    @Override
    @Transactional(readOnly = true)
    public List<PiezaResponseDTO> getAllPiezas(Integer tableroProyectoId) {
        return findTableroProyectoById(tableroProyectoId)
                .getPiezas()
                .stream()
                .map(piezaMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PiezaResponseDTO getPiezaById(Integer id) {
        return piezaMapper.toResponseDTO(findPiezaById(id));
    }

    @Override
    @Transactional
    public PiezaResponseDTO create(
            Integer tableroProyectoId,
            PiezaRequestDTO dto
    ) {
        TableroProyecto tableroProyecto =
                findTableroProyectoById(tableroProyectoId);

        validateProyectoModificable(tableroProyecto);

        Pieza pieza = piezaMapper.toEntity(dto);
        pieza.setTableroProyecto(tableroProyecto);

        validateDimensiones(pieza);

        Pieza piezaGuardada = piezaRepository.save(pieza);
        tableroProyecto.getPiezas().add(piezaGuardada);

        return piezaMapper.toResponseDTO(piezaGuardada);
    }

    @Override
    @Transactional
    public PiezaResponseDTO update(Integer id, PiezaUpdateDTO dto) {
        Pieza pieza = findPiezaById(id);

        validateProyectoModificable(pieza.getTableroProyecto());

        piezaMapper.updateEntity(dto, pieza);

        validateDimensiones(pieza);

        return piezaMapper.toResponseDTO(
                piezaRepository.save(pieza)
        );
    }

    @Override
    @Transactional
    public PiezaResponseDTO patch(Integer id, PiezaPatchDTO dto) {
        Pieza pieza = findPiezaById(id);

        validateProyectoModificable(pieza.getTableroProyecto());

        piezaMapper.patchEntity(dto, pieza);

        validateDimensiones(pieza);

        return piezaMapper.toResponseDTO(
                piezaRepository.save(pieza)
        );
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Pieza pieza = findPiezaById(id);

        validateProyectoModificable(pieza.getTableroProyecto());

        try {
            pieza.getTableroProyecto().getPiezas().remove(pieza);
            piezaRepository.delete(pieza);
            piezaRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(
                    "No se puede eliminar la pieza porque tiene registros asociados."
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isOwner(Integer id, String email) {
        return piezaRepository.findById(id)
                .map(pieza -> pieza.getTableroProyecto()
                        .getProyecto()
                        .getUsuario()
                        .getEmail()
                        .equals(email))
                .orElse(false);
    }

    private void validateProyectoModificable(
            TableroProyecto tableroProyecto
    ) {
        if ("pedido".equals(tableroProyecto.getProyecto().getEstado())) {
            throw new ConflictException(
                    "No se pueden modificar las piezas de un proyecto asociado a un pedido."
            );
        }
    }

    private void validateDimensiones(Pieza pieza) {
        TableroProyecto tableroProyecto = pieza.getTableroProyecto();

        boolean compatible = tableroRepository.findAll()
                .stream()
                .filter(tablero -> tablero.getTipoTablero().getId()
                        .equals(tableroProyecto.getTipoTablero().getId()))
                .filter(tablero -> tablero.getAcabado().getId()
                        .equals(tableroProyecto.getAcabado().getId()))
                .filter(tablero -> tablero.getGrosor().getId()
                        .equals(tableroProyecto.getGrosor().getId()))
                .anyMatch(tablero -> fitsFormato(
                        pieza, tablero.getFormato()
                ));

        if (!compatible) {
            throw new ConflictException(
                    "Las dimensiones de la pieza no son compatibles con los formatos de tablero disponibles."
            );
        }
    }

    private boolean fitsFormato(Pieza pieza, Formato formato) {
        boolean fitsNormal =
                pieza.getAnchoMm().compareTo(formato.getAnchoMm()) <= 0
                && pieza.getAltoMm().compareTo(formato.getAltoMm()) <= 0;

        boolean fitsRotated =
                Boolean.TRUE.equals(pieza.getRotacionPermitida())
                && pieza.getAnchoMm().compareTo(formato.getAltoMm()) <= 0
                && pieza.getAltoMm().compareTo(formato.getAnchoMm()) <= 0;

        return fitsNormal || fitsRotated;
    }

    private Pieza findPiezaById(Integer id) {
        return piezaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado la pieza."
                ));
    }

    private TableroProyecto findTableroProyectoById(Integer id) {
        return tableroProyectoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado el tablero del proyecto."
                ));
    }
}