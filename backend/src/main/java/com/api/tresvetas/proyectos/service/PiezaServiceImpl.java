package com.api.tresvetas.proyectos.service;

import com.api.tresvetas.catalogo.entity.Formato;
import com.api.tresvetas.catalogo.repository.TableroRepository;
import com.api.tresvetas.common.exception.base.ConflictException;
import com.api.tresvetas.common.exception.base.NotFoundException;
import com.api.tresvetas.optimizaciones.service.OptimizacionService;
import com.api.tresvetas.proyectos.dto.patch.PiezaPatchDTO;
import com.api.tresvetas.proyectos.dto.request.PiezaRequestDTO;
import com.api.tresvetas.proyectos.dto.response.PiezaResponseDTO;
import com.api.tresvetas.proyectos.dto.update.PiezaUpdateDTO;
import com.api.tresvetas.proyectos.entity.Pieza;
import com.api.tresvetas.proyectos.entity.TableroProyecto;
import com.api.tresvetas.proyectos.mapper.PiezaMapper;
import com.api.tresvetas.proyectos.repository.PiezaRepository;
import com.api.tresvetas.proyectos.repository.TableroProyectoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Describe el servicio de aplicación PiezaServiceImpl del dominio proyectos y su papel en la API.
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
    private final OptimizacionService optimizacionService;
    private final EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getAllPiezas definida por este componente.
     * @param tableroProyectoId parámetro de la operación
     */
    public List<PiezaResponseDTO> getAllPiezas(Integer tableroProyectoId) {
        return findTableroProyectoById(tableroProyectoId)
                .getPiezas()
                .stream()
                .map(piezaMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getPiezaById definida por este componente.
     * @param id parámetro de la operación
     */
    public PiezaResponseDTO getPiezaById(Integer id) {
        return piezaMapper.toResponseDTO(findPiezaById(id));
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación create definida por este componente.
     * @param tableroProyectoId parámetro de la operación
     * @param dto parámetro de la operación
     */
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
        optimizacionService.invalidarOptimizaciones(tableroProyectoId);

        Pieza piezaGuardada = piezaRepository.save(pieza);
        if (!tableroProyecto.getPiezas().contains(piezaGuardada)) {
            tableroProyecto.getPiezas().add(piezaGuardada);
        }

        return piezaMapper.toResponseDTO(piezaGuardada);
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación update definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     */
    public PiezaResponseDTO update(Integer id, PiezaUpdateDTO dto) {
        Pieza pieza = findPiezaById(id);

        validateProyectoModificable(pieza.getTableroProyecto());

        if (cambiaDistribucion(pieza, dto.getAnchoMm(), dto.getAltoMm(),
                dto.getCantidad(), dto.getRotacionPermitida())) {
            optimizacionService.invalidarOptimizaciones(
                    pieza.getTableroProyecto().getId());
        }

        piezaMapper.updateEntity(dto, pieza);

        validateDimensiones(pieza);

        return piezaMapper.toResponseDTO(
                piezaRepository.save(pieza)
        );
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación patch definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     */
    public PiezaResponseDTO patch(Integer id, PiezaPatchDTO dto) {
        Pieza pieza = findPiezaById(id);

        validateProyectoModificable(pieza.getTableroProyecto());

        if (cambiaDistribucion(pieza, dto.getAnchoMm(), dto.getAltoMm(),
                dto.getCantidad(), dto.getRotacionPermitida())) {
            optimizacionService.invalidarOptimizaciones(
                    pieza.getTableroProyecto().getId());
        }

        piezaMapper.patchEntity(dto, pieza);

        validateDimensiones(pieza);

        return piezaMapper.toResponseDTO(
                piezaRepository.save(pieza)
        );
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación delete definida por este componente.
     * @param id parámetro de la operación
     */
    public void delete(Integer id) {
        Pieza pieza = findPiezaById(id);

        validateProyectoModificable(pieza.getTableroProyecto());

        optimizacionService.invalidarOptimizaciones(
                pieza.getTableroProyecto().getId());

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
    /**
     * Ejecuta la operación isOwner definida por este componente.
     * @param id parámetro de la operación
     * @param email parámetro de la operación
     * @return resultado de la operación
     */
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
        var proyecto = tableroProyecto.getProyecto();
        if (entityManager.getLockMode(proyecto) != LockModeType.PESSIMISTIC_WRITE) {
            entityManager.refresh(proyecto, LockModeType.PESSIMISTIC_WRITE);
        }

        if ("pedido".equals(proyecto.getEstado())) {
            throw new ConflictException(
                    "No se pueden modificar las piezas de un proyecto asociado a un pedido."
            );
        }
    }

    private boolean cambiaDistribucion(Pieza pieza, BigDecimal ancho,
            BigDecimal alto, Integer cantidad, Boolean rotacion) {
        return (ancho != null && ancho.compareTo(pieza.getAnchoMm()) != 0)
                || (alto != null && alto.compareTo(pieza.getAltoMm()) != 0)
                || (cantidad != null && !Objects.equals(cantidad, pieza.getCantidad()))
                || (rotacion != null && !Objects.equals(rotacion, pieza.getRotacionPermitida()));
    }

    private void validateDimensiones(Pieza pieza) {
        TableroProyecto tableroProyecto = pieza.getTableroProyecto();

        boolean compatible = tableroRepository
                .findByTipoTableroIdAndAcabadoIdAndGrosorId(
                        tableroProyecto.getTipoTablero().getId(),
                        tableroProyecto.getAcabado().getId(),
                        tableroProyecto.getGrosor().getId()
                )
                .stream()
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