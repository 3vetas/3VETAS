package com.api.tresvetas.optimizaciones.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.api.tresvetas.catalogo.entity.Acabado;
import com.api.tresvetas.catalogo.entity.Grosor;
import com.api.tresvetas.catalogo.entity.Tablero;
import com.api.tresvetas.catalogo.entity.TipoTablero;
import com.api.tresvetas.catalogo.repository.TableroRepository;
import com.api.tresvetas.common.exception.base.ConflictException;
import com.api.tresvetas.optimizaciones.dto.patch.OptimizacionPatchDTO;
import com.api.tresvetas.optimizaciones.dto.request.OptimizacionRequestDTO;
import com.api.tresvetas.optimizaciones.dto.response.OptimizacionResponseDTO;
import com.api.tresvetas.optimizaciones.entity.Optimizacion;
import com.api.tresvetas.optimizaciones.mapper.OptimizacionMapper;
import com.api.tresvetas.optimizaciones.repository.DetalleOptimizacionRepository;
import com.api.tresvetas.optimizaciones.repository.DistribucionPiezaRepository;
import com.api.tresvetas.optimizaciones.repository.OptimizacionRepository;
import com.api.tresvetas.optimizaciones.repository.UnidadTableroOptimizacionRepository;
import com.api.tresvetas.proyectos.entity.Proyecto;
import com.api.tresvetas.proyectos.entity.TableroProyecto;
import com.api.tresvetas.proyectos.repository.TableroProyectoRepository;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.doNothing;

@ExtendWith(MockitoExtension.class)
class OptimizacionServiceImplTest {

    @Mock private OptimizacionRepository optimizacionRepository;
    @Mock private DetalleOptimizacionRepository detalleOptimizacionRepository;
    @Mock private UnidadTableroOptimizacionRepository unidadTableroOptimizacionRepository;
    @Mock private DistribucionPiezaRepository distribucionPiezaRepository;
    @Mock private TableroProyectoRepository tableroProyectoRepository;
    @Mock private TableroRepository tableroRepository;
    @Mock private OptimizacionMapper optimizacionMapper;
    @Mock private EntityManager entityManager;
    @Mock private CalculadorOptimizacion calculadorOptimizacion;
    @InjectMocks private OptimizacionServiceImpl servicio;

    private TableroProyecto agrupacion;
    private Proyecto proyecto;

    @BeforeEach
    void prepararAgrupacion() {
        proyecto = new Proyecto();
        proyecto.setEstado("borrador");
        proyecto.setTableros(List.of());
        TipoTablero tipo = new TipoTablero();
        tipo.setId(2);
        Acabado acabado = new Acabado();
        acabado.setId(3);
        Grosor grosor = new Grosor();
        grosor.setId(4);
        agrupacion = new TableroProyecto();
        agrupacion.setId(5);
        agrupacion.setProyecto(proyecto);
        agrupacion.setTipoTablero(tipo);
        agrupacion.setAcabado(acabado);
        agrupacion.setGrosor(grosor);
    }

    @Test
    @DisplayName("Rechaza optimizar una agrupación sin piezas")
    void createRechazaAgrupacionSinPiezas() {
        // Arrange
        when(tableroProyectoRepository.findById(5)).thenReturn(Optional.of(agrupacion));
        doNothing().when(entityManager).lock(any(), any());

        // Act & Assert
        assertThrows(ConflictException.class, () -> servicio.create(new OptimizacionRequestDTO(5)));
        verify(tableroRepository, never()).findByTipoTableroIdAndAcabadoIdAndGrosorIdAndActivoTrueAndStockActualGreaterThan(any(), any(), any(), any());
    }

    @Test
    @DisplayName("Rechaza optimizar cuando no hay tableros compatibles")
    void createRechazaSinTablerosCompatibles() {
        // Arrange
        agrupacion.setPiezas(List.of(new com.api.tresvetas.proyectos.entity.Pieza()));
        when(tableroProyectoRepository.findById(5)).thenReturn(Optional.of(agrupacion));
        doNothing().when(entityManager).lock(any(), any());
        when(tableroRepository.findByTipoTableroIdAndAcabadoIdAndGrosorIdAndActivoTrueAndStockActualGreaterThan(2, 3, 4, 0)).thenReturn(List.of());

        // Act & Assert
        assertThrows(ConflictException.class, () -> servicio.create(new OptimizacionRequestDTO(5)));
    }

    @Test
    @DisplayName("Rechaza una actualización de optimización si el proyecto ya es un pedido")
    void patchRechazaProyectoConvertidoEnPedido() {
        // Arrange
        proyecto.setEstado("pedido");
        Optimizacion optimizacion = new Optimizacion();
        optimizacion.setTableroProyecto(agrupacion);
        when(optimizacionRepository.findById(9)).thenReturn(Optional.of(optimizacion));
        doNothing().when(entityManager).lock(any(), any());

        // Act & Assert
        assertThrows(ConflictException.class, () -> servicio.patch(9, new OptimizacionPatchDTO(true)));
        verify(optimizacionRepository, never()).saveAndFlush(any());
    }
}