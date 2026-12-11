package com.api.tresvetas.optimizaciones.mapper;

import com.api.tresvetas.optimizaciones.dto.patch.OptimizacionPatchDTO;
import com.api.tresvetas.optimizaciones.dto.response.OptimizacionResponseDTO;
import com.api.tresvetas.optimizaciones.entity.Optimizacion;
import com.api.tresvetas.proyectos.entity.TableroProyecto;
import java.math.BigDecimal;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * Describe el mapper de entidades y DTO OptimizacionMapper del dominio optimizaciones y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Mapper(
        componentModel = "spring",
        uses = DetalleOptimizacionMapper.class
)
public interface OptimizacionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tableroProyecto", source = "tableroProyecto")
    @Mapping(target = "nombreOpcion", source = "nombreOpcion")
    @Mapping(target = "superficieUtilizada", source = "superficieUtilizada")
    @Mapping(target = "superficieDesperdiciada", source = "superficieDesperdiciada")
    @Mapping(target = "porcentajeAprovechamiento", source = "porcentajeAprovechamiento")
    @Mapping(target = "costeEstimado", source = "costeEstimado")
    @Mapping(target = "seleccionada", ignore = true)
    @Mapping(target = "fechaCalculo", ignore = true)
    @Mapping(target = "detalles", ignore = true)
    Optimizacion toEntity(
            TableroProyecto tableroProyecto,
            String nombreOpcion,
            BigDecimal superficieUtilizada,
            BigDecimal superficieDesperdiciada,
            BigDecimal porcentajeAprovechamiento,
            BigDecimal costeEstimado
    );

    @Mapping(target = "tableroProyectoId", source = "tableroProyecto.id")
    OptimizacionResponseDTO toResponseDTO(Optimizacion entity);

    @BeanMapping(
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
    )
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tableroProyecto", ignore = true)
    @Mapping(target = "nombreOpcion", ignore = true)
    @Mapping(target = "superficieUtilizada", ignore = true)
    @Mapping(target = "superficieDesperdiciada", ignore = true)
    @Mapping(target = "porcentajeAprovechamiento", ignore = true)
    @Mapping(target = "costeEstimado", ignore = true)
    @Mapping(target = "fechaCalculo", ignore = true)
    @Mapping(target = "detalles", ignore = true)
    void patchEntity(
            OptimizacionPatchDTO dto,
            @MappingTarget Optimizacion entity
    );
}