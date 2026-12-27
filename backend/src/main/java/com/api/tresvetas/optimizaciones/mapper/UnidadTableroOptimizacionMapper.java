package com.api.tresvetas.optimizaciones.mapper;

import com.api.tresvetas.optimizaciones.dto.response.UnidadTableroOptimizacionResponseDTO;
import com.api.tresvetas.optimizaciones.entity.UnidadTableroOptimizacion;
import org.mapstruct.Mapper;

/**
 * Representa mapper de conversión entre modelos UnidadTableroOptimizacionMapper del dominio optimizaciones. Su comportamiento se define por sus operaciones y relaciones declaradas en esta clase.
 *
 * @author Jabier Zurro Aduriz
 */
@Mapper(
        componentModel = "spring",
        uses = DistribucionPiezaMapper.class
)
public interface UnidadTableroOptimizacionMapper {

    UnidadTableroOptimizacionResponseDTO toResponseDTO(
            UnidadTableroOptimizacion entity
    );
}
